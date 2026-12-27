/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjFloatConsumer;
import com.cleanroommc.vectra.api.function.ObjFloatPredicate;
import com.cleanroommc.vectra.api.function.ObjFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.ToFloatFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2FloatCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2FloatMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.enums.Enum2FloatMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.objs.Obj2FloatCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2FloatHashMap;
import com.cleanroommc.vectra.map.refs.Ref2FloatHashMap;
import com.cleanroommc.vectra.view.objs.Obj2FloatMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalDouble;
import java.util.Spliterator;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

@SuppressWarnings("unchecked")
public final class ImmutableObj2FloatMap<K> implements Obj2FloatMap<K>, Immutable {

    @SuppressWarnings("rawtypes")
    private static final ImmutableObj2FloatMap EMPTY = new ImmutableObj2FloatMap(new Obj2FloatHashMap<>());

    private final Object[] keys;
    private final int[] hashes;
    private final float[] values;
    private final int size;

    private ImmutableObj2FloatMap(Obj2FloatHashMap<K> map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new Object[capacity];
        hashes = new int[capacity];
        values = new float[capacity];
        size = map.size();
        map.forEach(this::fill);
    }

    public static <K> Obj2FloatMap<K> empty() {
        return (Obj2FloatMap<K>) EMPTY;
    }

    public static <K> Obj2FloatMap<K> of(Object[] keys, float[] values) {
        Obj2FloatHashMap<K> map = new Obj2FloatHashMap<>(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put((K) keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableObj2FloatMap<>(map);
    }

    public static <K> Obj2FloatMap<K> copyOf(Obj2FloatMap<K> map) {
        if (map instanceof ImmutableObj2FloatMap || map instanceof ImmutableKeyedObj2FloatMap) {
            return map;
        }
        if (Contracts.keySemantics(map) == KeySemantics.Identity.class) {
            return new ImmutableKeyedObj2FloatMap.ByIdentity<>(new Ref2FloatHashMap<>(map));
        }
        if (Contracts.keySemantics(map) instanceof HashStrategy<?> strategy) {
            Obj2FloatCustomHashMap<K> copy = new Obj2FloatCustomHashMap<>(map.size(),
                    (HashStrategy<? super K>) strategy);
            copy.putAll(map);
            return new ImmutableKeyedObj2FloatMap.ByStrategy<>(copy);
        }
        if (map instanceof Enum2FloatMap<?> enums) {
            return new ImmutableKeyedObj2FloatMap<>((Obj2FloatMap<K>) new Enum2FloatMap<>(enums));
        }
        return map.isEmpty() ? empty() : new ImmutableObj2FloatMap<>(new Obj2FloatHashMap<>(map));
    }

    public static <K> Obj2FloatMap<K> wrap(Obj2FloatHashMap<K> map) {
        return map.isEmpty() ? empty() : new ImmutableObj2FloatMap<>(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public float get(K key) {
        return getOrDefault(key, 0);
    }

    @Override
    public float getOrDefault(K key, float fallback) {
        int hash = Hashing.tag(key.hashCode());
        Object[] keys = this.keys;
        int[] hashes = this.hashes;
        int mask = hashes.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            int h = hashes[i];
            if (h == hash && key.equals(keys[i])) {
                return values[i];
            }
            if (h == 0) {
                return fallback;
            }
        }
    }

    @Override
    public OptionalDouble getOptional(K key) {
        int slot = find(key, Hashing.tag(key.hashCode()));
        return slot < 0 ? OptionalDouble.empty() : OptionalDouble.of(values[slot]);
    }

    @Override
    public boolean containsKey(K key) {
        return find(key, Hashing.tag(key.hashCode())) >= 0;
    }

    @Override
    public boolean containsValue(float value) {
        return !forEachWhile((_, v) -> Float.floatToIntBits(v) != Float.floatToIntBits(value));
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
        Object[] keys = this.keys;
        float[] values = this.values;
        for (int i = keys.length - 1; i >= 0; i--) {
            Object k = keys[i];
            if (k != null && !action.test((K) k, values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public float put(K key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float putIfAbsent(K key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2FloatMap<? extends K> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(K key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAdd(K key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float updateAndGet(K key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndUpdate(K key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(K key, ToFloatFunction<? super K> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfPresent(K key, ObjFloatToFloatFunction<? super K> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float merge(K key, float value, FloatBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(ObjFloatPredicate<? super K> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Stream<K> keyStream() {
        return StreamSupport.stream(SlotSpliterator.ofObj(hashes, -1, size, keys,
                        Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public DoubleStream valueStream() {
        return StreamSupport.doubleStream(SlotSpliterator.ofFloat(hashes, -1, size, values, Spliterator.NONNULL),
                false);
    }

    @Override
    public Obj2FloatCursor<K> cursor() {
        return new Obj2FloatCursor<K>() {

            private int pos = keys.length;
            private int remaining = size;
            private int current = -1;

            @Override
            public boolean hasNext() {
                return remaining != 0;
            }

            @Override
            public void next() {
                if (remaining == 0) {
                    throw new NoSuchElementException();
                }
                remaining--;
                int[] hashes = ImmutableObj2FloatMap.this.hashes;
                int p = pos - 1;
                while (hashes[p] == 0) {
                    p--;
                }
                pos = p;
                current = p;
            }

            @Override
            public K key() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return (K) keys[current];
            }

            @Override
            public float value() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return values[current];
            }

            @Override
            public void value(float value) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<K, Float> asMap() {
        return new Obj2FloatMapView<>(this);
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

    private int find(K key, int hash) {
        Object[] keys = this.keys;
        int[] hashes = this.hashes;
        int mask = hashes.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            int h = hashes[i];
            if (h == 0) {
                return -1;
            }
            if (h == hash && key.equals(keys[i])) {
                return i;
            }
        }
    }

    private void fill(K key, float value) {
        int hash = Hashing.tag(key.hashCode());
        int mask = hashes.length - 1;
        int i = hash & mask;
        while (hashes[i] != 0) {
            i = (i + 1) & mask;
        }
        hashes[i] = hash;
        keys[i] = key;
        values[i] = value;
    }

}
