/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.enums.Enum2ObjMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.objs.Obj2ObjCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2ObjHashMap;
import com.cleanroommc.vectra.map.refs.Ref2ObjHashMap;
import com.cleanroommc.vectra.view.objs.Obj2ObjMapView;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Spliterator;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

@SuppressWarnings("unchecked")
public final class ImmutableObj2ObjMap<K, V> implements Obj2ObjMap<K, V>, Immutable {

    @SuppressWarnings("rawtypes")
    private static final ImmutableObj2ObjMap EMPTY = new ImmutableObj2ObjMap(new Obj2ObjHashMap<>());

    private final Object[] keys;
    private final int[] hashes;
    private final Object[] values;
    private final int size;

    private ImmutableObj2ObjMap(Obj2ObjHashMap<K, V> map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new Object[capacity];
        hashes = new int[capacity];
        values = new Object[capacity];
        size = map.size();
        map.forEach(this::fill);
    }

    public static <K, V> Obj2ObjMap<K, V> empty() {
        return (Obj2ObjMap<K, V>) EMPTY;
    }

    public static <K, V> Obj2ObjMap<K, V> of(Object[] keys, Object[] values) {
        Obj2ObjHashMap<K, V> map = new Obj2ObjHashMap<>(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put((K) keys[i], (V) values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableObj2ObjMap<>(map);
    }

    public static <K, V> Obj2ObjMap<K, V> copyOf(Obj2ObjMap<K, ? extends V> map) {
        if (map instanceof ImmutableObj2ObjMap || map instanceof ImmutableKeyedObj2ObjMap) {
            return (Obj2ObjMap<K, V>) map;
        }
        if (Contracts.keySemantics(map) == KeySemantics.Identity.class) {
            return new ImmutableKeyedObj2ObjMap.ByIdentity<>(new Ref2ObjHashMap<>(map));
        }
        if (Contracts.keySemantics(map) instanceof HashStrategy<?> strategy) {
            Obj2ObjCustomHashMap<K, V> copy = new Obj2ObjCustomHashMap<>(map.size(),
                    (HashStrategy<? super K>) strategy);
            copy.putAll(map);
            return new ImmutableKeyedObj2ObjMap.ByStrategy<>(copy);
        }
        if (map instanceof Enum2ObjMap<?, ?> enums) {
            return new ImmutableKeyedObj2ObjMap<>((Obj2ObjMap<K, V>) new Enum2ObjMap<>(enums));
        }
        return map.isEmpty() ? empty() : new ImmutableObj2ObjMap<>(new Obj2ObjHashMap<>(map));
    }

    public static <K, V> Obj2ObjMap<K, V> copyOf(Map<K, ? extends V> map) {
        Object semantics = Contracts.keySemantics(map);
        if (map instanceof IdentityHashMap || semantics == KeySemantics.Identity.class) {
            return new ImmutableKeyedObj2ObjMap.ByIdentity<>(new Ref2ObjHashMap<>(map));
        }
        if (semantics instanceof HashStrategy<?> strategy) {
            Obj2ObjCustomHashMap<K, V> copy = new Obj2ObjCustomHashMap<>(map.size(),
                    (HashStrategy<? super K>) strategy);
            map.forEach(copy::put);
            return new ImmutableKeyedObj2ObjMap.ByStrategy<>(copy);
        }
        return map.isEmpty() ? empty() : new ImmutableObj2ObjMap<>(new Obj2ObjHashMap<>(map));
    }

    public static <K, V> Obj2ObjMap<K, V> wrap(Obj2ObjHashMap<K, V> map) {
        return map.isEmpty() ? empty() : new ImmutableObj2ObjMap<>(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public V get(K key) {
        return getOrDefault(key, null);
    }

    @Override
    public V getOrDefault(K key, V fallback) {
        int hash = Hashing.tag(key.hashCode());
        Object[] keys = this.keys;
        int[] hashes = this.hashes;
        int mask = hashes.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            int h = hashes[i];
            if (h == hash && key.equals(keys[i])) {
                return (V) values[i];
            }
            if (h == 0) {
                return fallback;
            }
        }
    }

    @Override
    public boolean containsKey(K key) {
        return find(key, Hashing.tag(key.hashCode())) >= 0;
    }

    @Override
    public boolean containsValue(V value) {
        return !forEachWhile((_, v) -> !v.equals(value));
    }

    @Override
    public void forEach(BiConsumer<? super K, ? super V> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(BiPredicate<? super K, ? super V> action) {
        Object[] keys = this.keys;
        Object[] values = this.values;
        for (int i = keys.length - 1; i >= 0; i--) {
            Object k = keys[i];
            if (k != null && !action.test((K) k, (V) values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public V put(K key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V putIfAbsent(K key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2ObjMap<? extends K, ? extends V> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Map<? extends K, ? extends V> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(K key, Function<? super K, ? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(BiPredicate<? super K, ? super V> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Stream<K> keyStream() {
        return StreamSupport.stream(SlotSpliterator.ofObj(hashes, -1, size, keys,
                        Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public Stream<V> valueStream() {
        return StreamSupport.stream(SlotSpliterator.ofObj(hashes, -1, size, values, Spliterator.NONNULL), false);
    }

    @Override
    public Obj2ObjCursor<K, V> cursor() {
        return new Obj2ObjCursor<K, V>() {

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
                int[] hashes = ImmutableObj2ObjMap.this.hashes;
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
            public V value() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return (V) values[current];
            }

            @Override
            public void value(V value) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<K, V> asMap() {
        return new Obj2ObjMapView<>(this);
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

    private void fill(K key, V value) {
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
