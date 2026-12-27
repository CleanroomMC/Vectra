/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjIntPredicate;
import com.cleanroommc.vectra.api.function.ObjIntToIntFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2IntCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2IntMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.enums.Enum2IntMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.objs.Obj2IntCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2IntHashMap;
import com.cleanroommc.vectra.map.refs.Ref2IntHashMap;
import com.cleanroommc.vectra.view.objs.Obj2IntMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.function.ObjIntConsumer;
import java.util.function.ToIntFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

@SuppressWarnings("unchecked")
public final class ImmutableObj2IntMap<K> implements Obj2IntMap<K>, Immutable {

    @SuppressWarnings("rawtypes")
    private static final ImmutableObj2IntMap EMPTY = new ImmutableObj2IntMap(new Obj2IntHashMap<>());

    private final Object[] keys;
    private final int[] hashes;
    private final int[] values;
    private final int size;

    private ImmutableObj2IntMap(Obj2IntHashMap<K> map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new Object[capacity];
        hashes = new int[capacity];
        values = new int[capacity];
        size = map.size();
        map.forEach(this::fill);
    }

    public static <K> Obj2IntMap<K> empty() {
        return (Obj2IntMap<K>) EMPTY;
    }

    public static <K> Obj2IntMap<K> of(Object[] keys, int[] values) {
        Obj2IntHashMap<K> map = new Obj2IntHashMap<>(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put((K) keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableObj2IntMap<>(map);
    }

    public static <K> Obj2IntMap<K> copyOf(Obj2IntMap<K> map) {
        if (map instanceof ImmutableObj2IntMap || map instanceof ImmutableKeyedObj2IntMap) {
            return map;
        }
        if (Contracts.keySemantics(map) == KeySemantics.Identity.class) {
            return new ImmutableKeyedObj2IntMap.ByIdentity<>(new Ref2IntHashMap<>(map));
        }
        if (Contracts.keySemantics(map) instanceof HashStrategy<?> strategy) {
            Obj2IntCustomHashMap<K> copy = new Obj2IntCustomHashMap<>(map.size(), (HashStrategy<? super K>) strategy);
            copy.putAll(map);
            return new ImmutableKeyedObj2IntMap.ByStrategy<>(copy);
        }
        if (map instanceof Enum2IntMap<?> enums) {
            return new ImmutableKeyedObj2IntMap<>((Obj2IntMap<K>) new Enum2IntMap<>(enums));
        }
        return map.isEmpty() ? empty() : new ImmutableObj2IntMap<>(new Obj2IntHashMap<>(map));
    }

    public static <K> Obj2IntMap<K> wrap(Obj2IntHashMap<K> map) {
        return map.isEmpty() ? empty() : new ImmutableObj2IntMap<>(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public int get(K key) {
        return getOrDefault(key, 0);
    }

    @Override
    public int getOrDefault(K key, int fallback) {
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
    public OptionalInt getOptional(K key) {
        int slot = find(key, Hashing.tag(key.hashCode()));
        return slot < 0 ? OptionalInt.empty() : OptionalInt.of(values[slot]);
    }

    @Override
    public boolean containsKey(K key) {
        return find(key, Hashing.tag(key.hashCode())) >= 0;
    }

    @Override
    public boolean containsValue(int value) {
        return !forEachWhile((_, v) -> v != value);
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
        Object[] keys = this.keys;
        int[] values = this.values;
        for (int i = keys.length - 1; i >= 0; i--) {
            Object k = keys[i];
            if (k != null && !action.test((K) k, values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int put(K key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int putIfAbsent(K key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2IntMap<? extends K> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(K key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAdd(K key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int updateAndGet(K key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndUpdate(K key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(K key, ToIntFunction<? super K> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfPresent(K key, ObjIntToIntFunction<? super K> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int merge(K key, int value, IntBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(ObjIntPredicate<? super K> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Stream<K> keyStream() {
        return StreamSupport.stream(SlotSpliterator.ofObj(hashes, -1, size, keys,
                        Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public IntStream valueStream() {
        return StreamSupport.intStream(SlotSpliterator.ofInt(hashes, -1, size, values, Spliterator.NONNULL), false);
    }

    @Override
    public Obj2IntCursor<K> cursor() {
        return new Obj2IntCursor<K>() {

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
                int[] hashes = ImmutableObj2IntMap.this.hashes;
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
            public int value() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return values[current];
            }

            @Override
            public void value(int value) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<K, Integer> asMap() {
        return new Obj2IntMapView<>(this);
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

    private void fill(K key, int value) {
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
