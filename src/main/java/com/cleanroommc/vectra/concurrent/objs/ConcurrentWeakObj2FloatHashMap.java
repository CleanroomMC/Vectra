/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.objs;

import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.function.ObjFloatConsumer;
import com.cleanroommc.vectra.api.function.ObjFloatPredicate;
import com.cleanroommc.vectra.api.function.ObjFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.ObjIntToIntFunction;
import com.cleanroommc.vectra.api.function.ToFloatFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2FloatCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2FloatMap;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.view.objs.Obj2FloatMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalDouble;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.function.ToIntFunction;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

/**
 * Concurrent {@link Obj2FloatMap} that holds its keys weakly, like {@link java.util.WeakHashMap}. Every operation on a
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
public final class ConcurrentWeakObj2FloatHashMap<K> extends ConcurrentWeakObjHashCore<K> implements Obj2FloatMap<K> {

    /**
     * Creates an empty map.
     */
    public ConcurrentWeakObj2FloatHashMap() {
        super(Linear.DEFAULT_CAPACITY);
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public ConcurrentWeakObj2FloatHashMap(int expectedSize) {
        super(Math.min(Linear.sparseCapacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public ConcurrentWeakObj2FloatHashMap(Obj2FloatMap<? extends K> map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public float get(K key) {
        return Float.intBitsToFloat((int) (lookup(table, key, hash(key)) >>> 32));
    }

    @Override
    public float getOrDefault(K key, float fallback) {
        long v = lookup(table, key, hash(key));
        return (v & LIVE) != 0 ? Float.intBitsToFloat((int) (v >>> 32)) : fallback;
    }

    @Override
    public OptionalDouble getOptional(K key) {
        long v = lookup(table, key, hash(key));
        return (v & LIVE) != 0 ? OptionalDouble.of(Float.intBitsToFloat((int) (v >>> 32))) : OptionalDouble.empty();
    }

    @Override
    public boolean containsKey(K key) {
        return (lookup(table, key, hash(key)) & LIVE) != 0;
    }

    @Override
    public boolean containsValue(float value) {
        return !forEachWhile((_, v) -> Float.floatToIntBits(v) != Float.floatToIntBits(value));
    }

    @Override
    public float put(K key, float value) {
        return Float.intBitsToFloat(write(key, PUT, Float.floatToIntBits(value), null));
    }

    @Override
    public float putIfAbsent(K key, float value) {
        return Float.intBitsToFloat(write(key, PUT_IF_ABSENT, Float.floatToIntBits(value), null));
    }

    @Override
    public float remove(K key) {
        return Float.intBitsToFloat(write(key, REMOVE, 0, null));
    }

    @Override
    public void clear() {
        forEach((k, _) -> remove(k));
    }

    @Override
    public float addAndGet(K key, float delta) {
        return Float.intBitsToFloat(write(key, UPDATE_AND_GET, 0,
                (IntUnaryOperator) v -> Float.floatToIntBits(Float.intBitsToFloat(v) + delta)));
    }

    @Override
    public float getAndAdd(K key, float delta) {
        return Float.intBitsToFloat(write(key, GET_AND_UPDATE, 0,
                (IntUnaryOperator) v -> Float.floatToIntBits(Float.intBitsToFloat(v) + delta)));
    }

    @Override
    public float updateAndGet(K key, FloatUnaryOperator update) {
        return Float.intBitsToFloat(write(key, UPDATE_AND_GET, 0,
                (IntUnaryOperator) v -> Float.floatToIntBits(update.applyAsFloat(Float.intBitsToFloat(v)))));
    }

    @Override
    public float getAndUpdate(K key, FloatUnaryOperator update) {
        return Float.intBitsToFloat(write(key, GET_AND_UPDATE, 0,
                (IntUnaryOperator) v -> Float.floatToIntBits(update.applyAsFloat(Float.intBitsToFloat(v)))));
    }

    @Override
    public float computeIfAbsent(K key, ToFloatFunction<? super K> mapping) {
        return Float.intBitsToFloat(write(key, COMPUTE_IF_ABSENT, 0,
                (ToIntFunction<? super K>) k -> Float.floatToIntBits(mapping.applyAsFloat(k))));
    }

    @Override
    public float computeIfPresent(K key, ObjFloatToFloatFunction<? super K> remapping) {
        return Float.intBitsToFloat(write(key, COMPUTE_IF_PRESENT, 0, (ObjIntToIntFunction<? super K>) (k,
                        v) -> Float.floatToIntBits(remapping.applyAsFloat(k, Float.intBitsToFloat(v)))));
    }

    @Override
    public float merge(K key, float value, FloatBinaryOperator remapping) {
        return Float.intBitsToFloat(write(key, MERGE, Float.floatToIntBits(value), (IntBinaryOperator) (a,
                        b) -> Float.floatToIntBits(remapping.applyAsFloat(Float.intBitsToFloat(a),
                        Float.intBitsToFloat(b)))));
    }

    @Override
    public void forEach(ObjFloatConsumer<? super K> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ObjFloatPredicate<? super K> action) {
        return scan((k, v) -> action.test(k, Float.intBitsToFloat(v)));
    }

    @Override
    public boolean removeIf(ObjFloatPredicate<? super K> filter) {
        boolean[] removed = { false };
        forEach((k, v) -> {
            if (filter.test(k, v)) {
                removed[0] |= write(k, REMOVE_IF, Float.floatToIntBits(v), null) != 0;
            }
        });
        return removed[0];
    }

    @Override
    public Stream<K> keyStream() {
        return Arrays.stream((K[]) new Cursor().keys);
    }

    @Override
    public DoubleStream valueStream() {
        return ArraySpliterators.stream(new Cursor().values);
    }

    @Override
    public Obj2FloatCursor<K> cursor() {
        return new Cursor();
    }

    @Override
    public Map<K, Float> asMap() {
        return new Obj2FloatMapView<>(this, this::putBoxed, this::removeBoxed, this::removeEntry);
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

    private Float putBoxed(K key, float value) {
        boolean[] present = new boolean[1];
        float old = Float.intBitsToFloat(write(key, PUT, Float.floatToIntBits(value), present));
        return present[0] ? old : null;
    }

    private Float removeBoxed(K key) {
        boolean[] present = new boolean[1];
        float old = Float.intBitsToFloat(write(key, REMOVE, 0, present));
        return present[0] ? old : null;
    }

    private boolean removeEntry(K key, float value) {
        return write(key, REMOVE_IF, Float.floatToIntBits(value), this) != 0;
    }

    private final class Cursor implements Obj2FloatCursor<K> {

        final Object[] keys;
        final float[] values;

        private int pos = -1;
        private boolean removed;

        Cursor() {
            Object[][] snapshotKeys = { new Object[Math.max(size(), 8)] };
            float[][] snapshotValues = { new float[snapshotKeys[0].length] };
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
        public float value() {
            return values[current()];
        }

        @Override
        public void value(float value) {
            int i = current();
            put((K) keys[i], value);
            values[i] = value;
        }

        @Override
        public void remove() {
            ConcurrentWeakObj2FloatHashMap.this.remove((K) keys[current()]);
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
