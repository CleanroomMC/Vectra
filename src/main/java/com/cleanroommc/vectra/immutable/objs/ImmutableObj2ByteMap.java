/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjByteConsumer;
import com.cleanroommc.vectra.api.function.ObjBytePredicate;
import com.cleanroommc.vectra.api.function.ObjByteToByteFunction;
import com.cleanroommc.vectra.api.function.ToByteFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2ByteCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ByteMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.enums.Enum2ByteMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.objs.Obj2ByteCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2ByteHashMap;
import com.cleanroommc.vectra.map.refs.Ref2ByteHashMap;
import com.cleanroommc.vectra.view.objs.Obj2ByteMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

@SuppressWarnings("unchecked")
public final class ImmutableObj2ByteMap<K> implements Obj2ByteMap<K>, Immutable {

    @SuppressWarnings("rawtypes")
    private static final ImmutableObj2ByteMap EMPTY = new ImmutableObj2ByteMap(new Obj2ByteHashMap<>());

    private final Object[] keys;
    private final int[] hashes;
    private final byte[] values;
    private final int size;

    private ImmutableObj2ByteMap(Obj2ByteHashMap<K> map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new Object[capacity];
        hashes = new int[capacity];
        values = new byte[capacity];
        size = map.size();
        map.forEach(this::fill);
    }

    public static <K> Obj2ByteMap<K> empty() {
        return (Obj2ByteMap<K>) EMPTY;
    }

    public static <K> Obj2ByteMap<K> of(Object[] keys, byte[] values) {
        Obj2ByteHashMap<K> map = new Obj2ByteHashMap<>(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put((K) keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableObj2ByteMap<>(map);
    }

    public static <K> Obj2ByteMap<K> copyOf(Obj2ByteMap<K> map) {
        if (map instanceof ImmutableObj2ByteMap || map instanceof ImmutableKeyedObj2ByteMap) {
            return map;
        }
        if (Contracts.keySemantics(map) == KeySemantics.Identity.class) {
            return new ImmutableKeyedObj2ByteMap.ByIdentity<>(new Ref2ByteHashMap<>(map));
        }
        if (Contracts.keySemantics(map) instanceof HashStrategy<?> strategy) {
            Obj2ByteCustomHashMap<K> copy = new Obj2ByteCustomHashMap<>(map.size(), (HashStrategy<? super K>) strategy);
            copy.putAll(map);
            return new ImmutableKeyedObj2ByteMap.ByStrategy<>(copy);
        }
        if (map instanceof Enum2ByteMap<?> enums) {
            return new ImmutableKeyedObj2ByteMap<>((Obj2ByteMap<K>) new Enum2ByteMap<>(enums));
        }
        return map.isEmpty() ? empty() : new ImmutableObj2ByteMap<>(new Obj2ByteHashMap<>(map));
    }

    public static <K> Obj2ByteMap<K> wrap(Obj2ByteHashMap<K> map) {
        return map.isEmpty() ? empty() : new ImmutableObj2ByteMap<>(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public byte get(K key) {
        return getOrDefault(key, (byte) 0);
    }

    @Override
    public byte getOrDefault(K key, byte fallback) {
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
    public boolean containsValue(byte value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public void forEach(ObjByteConsumer<? super K> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ObjBytePredicate<? super K> action) {
        Object[] keys = this.keys;
        byte[] values = this.values;
        for (int i = keys.length - 1; i >= 0; i--) {
            Object k = keys[i];
            if (k != null && !action.test((K) k, values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public byte put(K key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte putIfAbsent(K key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2ByteMap<? extends K> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(K key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndAdd(K key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte updateAndGet(K key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndUpdate(K key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(K key, ToByteFunction<? super K> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfPresent(K key, ObjByteToByteFunction<? super K> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte merge(K key, byte value, ByteBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(ObjBytePredicate<? super K> filter) {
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
        return StreamSupport.intStream(SlotSpliterator.ofByte(hashes, -1, size, values, Spliterator.NONNULL), false);
    }

    @Override
    public Obj2ByteCursor<K> cursor() {
        return new Obj2ByteCursor<K>() {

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
                int[] hashes = ImmutableObj2ByteMap.this.hashes;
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
            public byte value() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return values[current];
            }

            @Override
            public void value(byte value) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<K, Byte> asMap() {
        return new Obj2ByteMapView<>(this);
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

    private void fill(K key, byte value) {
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
