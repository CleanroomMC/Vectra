/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjCharConsumer;
import com.cleanroommc.vectra.api.function.ObjCharPredicate;
import com.cleanroommc.vectra.api.function.ObjCharToCharFunction;
import com.cleanroommc.vectra.api.function.ToCharFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2CharCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2CharMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.enums.Enum2CharMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.objs.Obj2CharCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2CharHashMap;
import com.cleanroommc.vectra.map.refs.Ref2CharHashMap;
import com.cleanroommc.vectra.view.objs.Obj2CharMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

@SuppressWarnings("unchecked")
public final class ImmutableObj2CharMap<K> implements Obj2CharMap<K>, Immutable {

    @SuppressWarnings("rawtypes")
    private static final ImmutableObj2CharMap EMPTY = new ImmutableObj2CharMap(new Obj2CharHashMap<>());

    private final Object[] keys;
    private final int[] hashes;
    private final char[] values;
    private final int size;

    private ImmutableObj2CharMap(Obj2CharHashMap<K> map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new Object[capacity];
        hashes = new int[capacity];
        values = new char[capacity];
        size = map.size();
        map.forEach(this::fill);
    }

    public static <K> Obj2CharMap<K> empty() {
        return (Obj2CharMap<K>) EMPTY;
    }

    public static <K> Obj2CharMap<K> of(Object[] keys, char[] values) {
        Obj2CharHashMap<K> map = new Obj2CharHashMap<>(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put((K) keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableObj2CharMap<>(map);
    }

    public static <K> Obj2CharMap<K> copyOf(Obj2CharMap<K> map) {
        if (map instanceof ImmutableObj2CharMap || map instanceof ImmutableKeyedObj2CharMap) {
            return map;
        }
        if (Contracts.keySemantics(map) == KeySemantics.Identity.class) {
            return new ImmutableKeyedObj2CharMap.ByIdentity<>(new Ref2CharHashMap<>(map));
        }
        if (Contracts.keySemantics(map) instanceof HashStrategy<?> strategy) {
            Obj2CharCustomHashMap<K> copy = new Obj2CharCustomHashMap<>(map.size(), (HashStrategy<? super K>) strategy);
            copy.putAll(map);
            return new ImmutableKeyedObj2CharMap.ByStrategy<>(copy);
        }
        if (map instanceof Enum2CharMap<?> enums) {
            return new ImmutableKeyedObj2CharMap<>((Obj2CharMap<K>) new Enum2CharMap<>(enums));
        }
        return map.isEmpty() ? empty() : new ImmutableObj2CharMap<>(new Obj2CharHashMap<>(map));
    }

    public static <K> Obj2CharMap<K> wrap(Obj2CharHashMap<K> map) {
        return map.isEmpty() ? empty() : new ImmutableObj2CharMap<>(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public char get(K key) {
        return getOrDefault(key, (char) 0);
    }

    @Override
    public char getOrDefault(K key, char fallback) {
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
    public boolean containsValue(char value) {
        return !forEachWhile((_, v) -> v != value);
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
        Object[] keys = this.keys;
        char[] values = this.values;
        for (int i = keys.length - 1; i >= 0; i--) {
            Object k = keys[i];
            if (k != null && !action.test((K) k, values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public char put(K key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char putIfAbsent(K key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2CharMap<? extends K> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(K key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAdd(K key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char updateAndGet(K key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndUpdate(K key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(K key, ToCharFunction<? super K> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfPresent(K key, ObjCharToCharFunction<? super K> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char merge(K key, char value, CharBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(ObjCharPredicate<? super K> filter) {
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
        return StreamSupport.intStream(SlotSpliterator.ofChar(hashes, -1, size, values, Spliterator.NONNULL), false);
    }

    @Override
    public Obj2CharCursor<K> cursor() {
        return new Obj2CharCursor<K>() {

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
                int[] hashes = ImmutableObj2CharMap.this.hashes;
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
            public char value() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return values[current];
            }

            @Override
            public void value(char value) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<K, Character> asMap() {
        return new Obj2CharMapView<>(this);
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

    private void fill(K key, char value) {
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
