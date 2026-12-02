/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.objs;

import com.cleanroommc.vectra.api.function.ObjIntPredicate;
import com.cleanroommc.vectra.api.function.ObjIntToIntFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2IntCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2IntMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.view.objs.Obj2IntMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.function.ObjIntConsumer;
import java.util.function.ToIntFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Concurrent {@link Obj2IntMap} that holds its keys weakly, like {@link java.util.WeakHashMap}. Every operation on a
 * single key is atomic and linearizable, and readers never write. Keys are compared with {@code equals} and must not be
 * {@code null}.
 *
 * <p>Once a key is only weakly reachable, the garbage collector may clear it, and its entry disappears from the map. An
 * equal key that is still reachable elsewhere does not keep the entry alive.
 *
 * <p>Keys, their cached hashes and value words sit in parallel arrays. A thread claims a slot with one CAS on a weak
 * reference to the key, then publishes the hash. A claimed reference stays in its slot until the table is replaced.
 * Each write is one CAS on the value word, and {@code addAndGet} and {@code getAndAdd} are one atomic add. Removal
 * clears the word, and the same key revives its slot. Tables of up to 128 slots give each value word its own cache
 * line.
 *
 * <p>Each slot holds a weak reference to its key. {@code size} and every write take cleared references off a
 * queue and remove their entries like {@code remove} does. Until then, a cleared entry still counts toward the size,
 * but reads skip it. Growth drops cleared entries.
 *
 * <p>An insert of a key whose removed slot still refers to a different, equal instance marks that slot dead and claims
 * its own, so the new entry does not disappear with the old instance.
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
public final class ConcurrentWeakObj2IntHashMap<K> extends ConcurrentWeakObjHashCore<K> implements Obj2IntMap<K> {

    /**
     * Creates an empty map.
     */
    public ConcurrentWeakObj2IntHashMap() {
        super(Linear.DEFAULT_CAPACITY);
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public ConcurrentWeakObj2IntHashMap(int expectedSize) {
        super(Math.min(Linear.sparseCapacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public ConcurrentWeakObj2IntHashMap(Obj2IntMap<? extends K> map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public int get(K key) {
        return (int) (lookup(table, key, hash(key)) >>> 32);
    }

    @Override
    public int getOrDefault(K key, int fallback) {
        long v = lookup(table, key, hash(key));
        return (v & LIVE) != 0 ? (int) (v >>> 32) : fallback;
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
    public boolean containsValue(int value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public int put(K key, int value) {
        return write(key, PUT, value, null);
    }

    @Override
    public int putIfAbsent(K key, int value) {
        return write(key, PUT_IF_ABSENT, value, null);
    }

    @Override
    public int remove(K key) {
        return write(key, REMOVE, 0, null);
    }

    @Override
    public void clear() {
        forEach((k, _) -> remove(k));
    }

    @Override
    public int addAndGet(K key, int delta) {
        return write(key, ADD_AND_GET, delta, null);
    }

    @Override
    public int getAndAdd(K key, int delta) {
        return write(key, GET_AND_ADD, delta, null);
    }

    @Override
    public int updateAndGet(K key, IntUnaryOperator update) {
        return write(key, UPDATE_AND_GET, 0, update);
    }

    @Override
    public int getAndUpdate(K key, IntUnaryOperator update) {
        return write(key, GET_AND_UPDATE, 0, update);
    }

    @Override
    public int computeIfAbsent(K key, ToIntFunction<? super K> mapping) {
        return write(key, COMPUTE_IF_ABSENT, 0, mapping);
    }

    @Override
    public int computeIfPresent(K key, ObjIntToIntFunction<? super K> remapping) {
        return write(key, COMPUTE_IF_PRESENT, 0, remapping);
    }

    @Override
    public int merge(K key, int value, IntBinaryOperator remapping) {
        return write(key, MERGE, value, remapping);
    }

    @Override
    public void forEach(ObjIntConsumer<? super K> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ObjIntPredicate<? super K> action) {
        return scan(action);
    }

    @Override
    public boolean removeIf(ObjIntPredicate<? super K> filter) {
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
        return IntStream.of(new Cursor().values);
    }

    @Override
    public Obj2IntCursor<K> cursor() {
        return new Cursor();
    }

    @Override
    public Map<K, Integer> asMap() {
        return new Obj2IntMapView<>(this, this::putBoxed, this::removeBoxed, this::removeEntry);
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

    private Integer putBoxed(K key, int value) {
        boolean[] present = new boolean[1];
        int old = write(key, PUT, value, present);
        return present[0] ? old : null;
    }

    private Integer removeBoxed(K key) {
        boolean[] present = new boolean[1];
        int old = write(key, REMOVE, 0, present);
        return present[0] ? old : null;
    }

    private boolean removeEntry(K key, int value) {
        return write(key, REMOVE_IF, value, this) != 0;
    }

    private final class Cursor implements Obj2IntCursor<K> {

        final Object[] keys;
        final int[] values;

        private int pos = -1;
        private boolean removed;

        Cursor() {
            Object[][] snapshotKeys = { new Object[Math.max(size(), 8)] };
            int[][] snapshotValues = { new int[snapshotKeys[0].length] };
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
        public int value() {
            return values[current()];
        }

        @Override
        public void value(int value) {
            int i = current();
            put((K) keys[i], value);
            values[i] = value;
        }

        @Override
        public void remove() {
            ConcurrentWeakObj2IntHashMap.this.remove((K) keys[current()]);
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
