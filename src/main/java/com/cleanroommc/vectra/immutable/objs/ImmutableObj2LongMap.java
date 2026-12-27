/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjLongPredicate;
import com.cleanroommc.vectra.api.function.ObjLongToLongFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2LongCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2LongMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.enums.Enum2LongMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.objs.Obj2LongCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2LongHashMap;
import com.cleanroommc.vectra.map.refs.Ref2LongHashMap;
import com.cleanroommc.vectra.view.objs.Obj2LongMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalLong;
import java.util.Spliterator;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.function.ObjLongConsumer;
import java.util.function.ToLongFunction;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

@SuppressWarnings("unchecked")
public final class ImmutableObj2LongMap<K> implements Obj2LongMap<K>, Immutable {

    @SuppressWarnings("rawtypes")
    private static final ImmutableObj2LongMap EMPTY = new ImmutableObj2LongMap(new Obj2LongHashMap<>());

    private final Object[] keys;
    private final int[] hashes;
    private final long[] values;
    private final int size;

    private ImmutableObj2LongMap(Obj2LongHashMap<K> map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new Object[capacity];
        hashes = new int[capacity];
        values = new long[capacity];
        size = map.size();
        map.forEach(this::fill);
    }

    public static <K> Obj2LongMap<K> empty() {
        return (Obj2LongMap<K>) EMPTY;
    }

    public static <K> Obj2LongMap<K> of(Object[] keys, long[] values) {
        Obj2LongHashMap<K> map = new Obj2LongHashMap<>(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put((K) keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableObj2LongMap<>(map);
    }

    public static <K> Obj2LongMap<K> copyOf(Obj2LongMap<K> map) {
        if (map instanceof ImmutableObj2LongMap || map instanceof ImmutableKeyedObj2LongMap) {
            return map;
        }
        if (Contracts.keySemantics(map) == KeySemantics.Identity.class) {
            return new ImmutableKeyedObj2LongMap.ByIdentity<>(new Ref2LongHashMap<>(map));
        }
        if (Contracts.keySemantics(map) instanceof HashStrategy<?> strategy) {
            Obj2LongCustomHashMap<K> copy = new Obj2LongCustomHashMap<>(map.size(), (HashStrategy<? super K>) strategy);
            copy.putAll(map);
            return new ImmutableKeyedObj2LongMap.ByStrategy<>(copy);
        }
        if (map instanceof Enum2LongMap<?> enums) {
            return new ImmutableKeyedObj2LongMap<>((Obj2LongMap<K>) new Enum2LongMap<>(enums));
        }
        return map.isEmpty() ? empty() : new ImmutableObj2LongMap<>(new Obj2LongHashMap<>(map));
    }

    public static <K> Obj2LongMap<K> wrap(Obj2LongHashMap<K> map) {
        return map.isEmpty() ? empty() : new ImmutableObj2LongMap<>(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public long get(K key) {
        return getOrDefault(key, 0);
    }

    @Override
    public long getOrDefault(K key, long fallback) {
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
    public OptionalLong getOptional(K key) {
        int slot = find(key, Hashing.tag(key.hashCode()));
        return slot < 0 ? OptionalLong.empty() : OptionalLong.of(values[slot]);
    }

    @Override
    public boolean containsKey(K key) {
        return find(key, Hashing.tag(key.hashCode())) >= 0;
    }

    @Override
    public boolean containsValue(long value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public void forEach(ObjLongConsumer<? super K> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ObjLongPredicate<? super K> action) {
        Object[] keys = this.keys;
        long[] values = this.values;
        for (int i = keys.length - 1; i >= 0; i--) {
            Object k = keys[i];
            if (k != null && !action.test((K) k, values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public long put(K key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long putIfAbsent(K key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2LongMap<? extends K> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(K key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAdd(K key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long updateAndGet(K key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndUpdate(K key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(K key, ToLongFunction<? super K> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfPresent(K key, ObjLongToLongFunction<? super K> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long merge(K key, long value, LongBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(ObjLongPredicate<? super K> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Stream<K> keyStream() {
        return StreamSupport.stream(SlotSpliterator.ofObj(hashes, -1, size, keys,
                        Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public LongStream valueStream() {
        return StreamSupport.longStream(SlotSpliterator.ofLong(hashes, -1, size, values, Spliterator.NONNULL), false);
    }

    @Override
    public Obj2LongCursor<K> cursor() {
        return new Obj2LongCursor<K>() {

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
                int[] hashes = ImmutableObj2LongMap.this.hashes;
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
            public long value() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return values[current];
            }

            @Override
            public void value(long value) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<K, Long> asMap() {
        return new Obj2LongMapView<>(this);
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

    private void fill(K key, long value) {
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
