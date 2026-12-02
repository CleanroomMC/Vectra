/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.refs;

import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.ObjCharConsumer;
import com.cleanroommc.vectra.api.function.ObjCharPredicate;
import com.cleanroommc.vectra.api.function.ObjCharToCharFunction;
import com.cleanroommc.vectra.api.function.ObjIntToIntFunction;
import com.cleanroommc.vectra.api.function.ToCharFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2CharCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2CharMap;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.view.objs.Obj2CharMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.function.ToIntFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Concurrent {@link Obj2CharMap} that compares keys by identity and hashes them with {@link System#identityHashCode},
 * like {@link java.util.IdentityHashMap}. Every operation on a single key is atomic and linearizable, and readers never
 * write. Keys must not be {@code null}.
 *
 * <p>Use this map when threads update separate values for distinct instances, even if the instances compare
 * equal. Use {@link Obj2CharMap#concurrent()} when equal keys should share a value.
 *
 * <p>Keys and value words sit in parallel arrays. A thread claims a slot with one CAS on the key. A claimed key stays
 * in its slot until the table is replaced, so readers need no second check. Each write is one CAS on the value word.
 * Removal clears the word, and the same key revives
 * its slot. A removed key stays reachable until the next resize, which copies only live entries. Tables of up to 128
 * slots give each value word its own cache line.
 *
 * <p>Growth copies live entries into a larger table, and threads that run into a copy help finish it in chunks. The
 * thread that marks an entry moving copies it alone, and others that need the entry wait for it.
 *
 * <p>The mapping functions of {@code updateAndGet}, {@code computeIfAbsent}, {@code merge} and the like may run more
 * than once under contention, and only the result that wins the CAS is kept. They must be free of side effects.
 *
 * <p>{@code size}, {@code forEach}, {@code clear}, cursors and streams are weakly consistent. Cursors and streams
 * traverse a snapshot taken when they are created.
 *
 * @param <K> the key type
 */
@SuppressWarnings("unchecked")
public final class ConcurrentRef2CharHashMap<K> extends ConcurrentRefHashCore<K> implements Obj2CharMap<K>,
        KeySemantics.Identity {

    /**
     * Creates an empty map.
     */
    public ConcurrentRef2CharHashMap() {
        super(Linear.DEFAULT_CAPACITY);
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public ConcurrentRef2CharHashMap(int expectedSize) {
        super(Math.min(Linear.sparseCapacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public ConcurrentRef2CharHashMap(Obj2CharMap<? extends K> map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public char get(K key) {
        return (char) ((int) (lookup(table, key, hash(key)) >>> 32));
    }

    @Override
    public char getOrDefault(K key, char fallback) {
        long v = lookup(table, key, hash(key));
        return (char) ((v & LIVE) != 0 ? (int) (v >>> 32) : fallback);
    }

    @Override
    public OptionalInt getOptional(K key) {
        long v = lookup(table, key, hash(key));
        return (v & LIVE) != 0 ? OptionalInt.of((int) (v >>> 32)) : OptionalInt.empty();
    }

    @Override
    public boolean containsKey(K key) {
        return (lookup(table, key, hash(key)) & LIVE) != 0;
    }

    @Override
    public boolean containsValue(char value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public char put(K key, char value) {
        return (char) write(key, PUT, value, null);
    }

    @Override
    public char putIfAbsent(K key, char value) {
        return (char) write(key, PUT_IF_ABSENT, value, null);
    }

    @Override
    public char remove(K key) {
        return (char) write(key, REMOVE, 0, null);
    }

    @Override
    public void clear() {
        forEach((k, _) -> remove(k));
    }

    @Override
    public char addAndGet(K key, char delta) {
        return (char) (write(key, UPDATE_AND_GET, 0, (IntUnaryOperator) v -> (char) (v + delta)));
    }

    @Override
    public char getAndAdd(K key, char delta) {
        return (char) (write(key, GET_AND_UPDATE, 0, (IntUnaryOperator) v -> (char) (v + delta)));
    }

    @Override
    public char updateAndGet(K key, CharUnaryOperator update) {
        return (char) (write(key, UPDATE_AND_GET, 0, (IntUnaryOperator) v -> (char) (update.applyAsChar((char) v))));
    }

    @Override
    public char getAndUpdate(K key, CharUnaryOperator update) {
        return (char) (write(key, GET_AND_UPDATE, 0, (IntUnaryOperator) v -> (char) (update.applyAsChar((char) v))));
    }

    @Override
    public char computeIfAbsent(K key, ToCharFunction<? super K> mapping) {
        return (char) (write(key, COMPUTE_IF_ABSENT, 0,
                (ToIntFunction<? super K>) k -> (char) (mapping.applyAsChar(k))));
    }

    @Override
    public char computeIfPresent(K key, ObjCharToCharFunction<? super K> remapping) {
        return (char) (write(key, COMPUTE_IF_PRESENT, 0, (ObjIntToIntFunction<? super K>) (k,
                        v) -> (char) (remapping.applyAsChar(k, (char) v))));
    }

    @Override
    public char merge(K key, char value, CharBinaryOperator remapping) {
        return (char) (write(key, MERGE, value, (IntBinaryOperator) (a, b) -> (char) (remapping.applyAsChar((char) a,
                        (char) b))));
    }

    @Override
    public void forEach(ObjCharConsumer<? super K> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ObjCharPredicate<? super K> action) {
        return scan((k, v) -> action.test(k, (char) v));
    }

    @Override
    public boolean removeIf(ObjCharPredicate<? super K> filter) {
        boolean[] removed = { false };
        forEach((k, v) -> {
            if (filter.test(k, v)) {
                removed[0] |= write(k, REMOVE_IF, v, null) != 0;
            }
        });
        return removed[0];
    }

    @Override
    public Stream<K> keyStream() {
        return Arrays.stream((K[]) new Cursor().keys);
    }

    @Override
    public IntStream valueStream() {
        return ArraySpliterators.stream(new Cursor().values);
    }

    @Override
    public Obj2CharCursor<K> cursor() {
        return new Cursor();
    }

    @Override
    public Map<K, Character> asMap() {
        return new Obj2CharMapView<>(this, this::putBoxed, this::removeBoxed, this::removeEntry);
    }

    @Override
    public boolean equals(Object o) {
        return Contracts.equals(this, o);
    }

    @Override
    public int hashCode() {
        return Contracts.hashCode(this);
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private Character putBoxed(K key, char value) {
        boolean[] present = new boolean[1];
        char old = (char) write(key, PUT, value, present);
        return present[0] ? old : null;
    }

    private Character removeBoxed(K key) {
        boolean[] present = new boolean[1];
        char old = (char) write(key, REMOVE, 0, present);
        return present[0] ? old : null;
    }

    private boolean removeEntry(K key, char value) {
        return write(key, REMOVE_IF, value, null) != 0;
    }

    private final class Cursor implements Obj2CharCursor<K> {

        final Object[] keys;
        final char[] values;

        private int pos = -1;
        private boolean removed;

        Cursor() {
            Object[][] snapshotKeys = { new Object[Math.max(size(), 8)] };
            char[][] snapshotValues = { new char[snapshotKeys[0].length] };
            int[] n = { 0 };
            forEach((k, v) -> {
                if (n[0] == snapshotKeys[0].length) {
                    snapshotKeys[0] = Arrays.copyOf(snapshotKeys[0], n[0] << 1);
                    snapshotValues[0] = Arrays.copyOf(snapshotValues[0], n[0] << 1);
                }
                snapshotKeys[0][n[0]] = k;
                snapshotValues[0][n[0]++] = v;
            });
            keys = Arrays.copyOf(snapshotKeys[0], n[0]);
            values = Arrays.copyOf(snapshotValues[0], n[0]);
        }

        @Override
        public boolean hasNext() {
            return pos + 1 < keys.length;
        }

        @Override
        public void next() {
            if (pos + 1 >= keys.length) {
                throw new NoSuchElementException();
            }
            pos++;
            removed = false;
        }

        @Override
        public K key() {
            return (K) keys[current()];
        }

        @Override
        public char value() {
            return values[current()];
        }

        @Override
        public void value(char value) {
            int i = current();
            put((K) keys[i], value);
            values[i] = value;
        }

        @Override
        public void remove() {
            ConcurrentRef2CharHashMap.this.remove((K) keys[current()]);
            removed = true;
        }

        private int current() {
            if (pos < 0 || removed) {
                throw new IllegalStateException();
            }
            return pos;
        }

    }

}
