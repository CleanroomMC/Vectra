/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjDoublePredicate;
import com.cleanroommc.vectra.api.function.ObjDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2DoubleCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2DoubleMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.enums.Enum2DoubleMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.objs.Obj2DoubleCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2DoubleHashMap;
import com.cleanroommc.vectra.map.refs.Ref2DoubleHashMap;
import com.cleanroommc.vectra.view.objs.Obj2DoubleMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalDouble;
import java.util.Spliterator;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.function.ObjDoubleConsumer;
import java.util.function.ToDoubleFunction;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

@SuppressWarnings("unchecked")
public final class ImmutableObj2DoubleMap<K> implements Obj2DoubleMap<K>, Immutable {

    @SuppressWarnings("rawtypes")
    private static final ImmutableObj2DoubleMap EMPTY = new ImmutableObj2DoubleMap(new Obj2DoubleHashMap<>());

    private final Object[] keys;
    private final int[] hashes;
    private final double[] values;
    private final int size;

    private ImmutableObj2DoubleMap(Obj2DoubleHashMap<K> map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new Object[capacity];
        hashes = new int[capacity];
        values = new double[capacity];
        size = map.size();
        map.forEach(this::fill);
    }

    public static <K> Obj2DoubleMap<K> empty() {
        return (Obj2DoubleMap<K>) EMPTY;
    }

    public static <K> Obj2DoubleMap<K> of(Object[] keys, double[] values) {
        Obj2DoubleHashMap<K> map = new Obj2DoubleHashMap<>(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put((K) keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableObj2DoubleMap<>(map);
    }

    public static <K> Obj2DoubleMap<K> copyOf(Obj2DoubleMap<K> map) {
        if (map instanceof ImmutableObj2DoubleMap || map instanceof ImmutableKeyedObj2DoubleMap) {
            return map;
        }
        if (Contracts.keySemantics(map) == KeySemantics.Identity.class) {
            return new ImmutableKeyedObj2DoubleMap.ByIdentity<>(new Ref2DoubleHashMap<>(map));
        }
        if (Contracts.keySemantics(map) instanceof HashStrategy<?> strategy) {
            Obj2DoubleCustomHashMap<K> copy = new Obj2DoubleCustomHashMap<>(map.size(),
                    (HashStrategy<? super K>) strategy);
            copy.putAll(map);
            return new ImmutableKeyedObj2DoubleMap.ByStrategy<>(copy);
        }
        if (map instanceof Enum2DoubleMap<?> enums) {
            return new ImmutableKeyedObj2DoubleMap<>((Obj2DoubleMap<K>) new Enum2DoubleMap<>(enums));
        }
        return map.isEmpty() ? empty() : new ImmutableObj2DoubleMap<>(new Obj2DoubleHashMap<>(map));
    }

    public static <K> Obj2DoubleMap<K> wrap(Obj2DoubleHashMap<K> map) {
        return map.isEmpty() ? empty() : new ImmutableObj2DoubleMap<>(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public double get(K key) {
        return getOrDefault(key, 0);
    }

    @Override
    public double getOrDefault(K key, double fallback) {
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
    public boolean containsValue(double value) {
        return !forEachWhile((_, v) -> Double.doubleToLongBits(v) != Double.doubleToLongBits(value));
    }

    @Override
    public void forEach(ObjDoubleConsumer<? super K> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ObjDoublePredicate<? super K> action) {
        Object[] keys = this.keys;
        double[] values = this.values;
        for (int i = keys.length - 1; i >= 0; i--) {
            Object k = keys[i];
            if (k != null && !action.test((K) k, values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public double put(K key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double putIfAbsent(K key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2DoubleMap<? extends K> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(K key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndAdd(K key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double updateAndGet(K key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndUpdate(K key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(K key, ToDoubleFunction<? super K> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfPresent(K key, ObjDoubleToDoubleFunction<? super K> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double merge(K key, double value, DoubleBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(ObjDoublePredicate<? super K> filter) {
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
        return StreamSupport.doubleStream(SlotSpliterator.ofDouble(hashes, -1, size, values, Spliterator.NONNULL),
                false);
    }

    @Override
    public Obj2DoubleCursor<K> cursor() {
        return new Obj2DoubleCursor<K>() {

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
                int[] hashes = ImmutableObj2DoubleMap.this.hashes;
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
            public double value() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return values[current];
            }

            @Override
            public void value(double value) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<K, Double> asMap() {
        return new Obj2DoubleMapView<>(this);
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

    private void fill(K key, double value) {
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
