/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortFunction;
import com.cleanroommc.vectra.api.function.ShortObjConsumer;
import com.cleanroommc.vectra.api.function.ShortObjFunction;
import com.cleanroommc.vectra.api.function.ShortObjPredicate;
import com.cleanroommc.vectra.api.map.shorts.Short2ObjCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2ObjMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.shorts.Short2ObjHashMap;
import com.cleanroommc.vectra.view.shorts.Short2ObjMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Spliterator;
import java.util.function.BiFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

@SuppressWarnings("unchecked")
public final class ImmutableShort2ObjMap<V> implements Short2ObjMap<V>, Immutable {

    @SuppressWarnings("rawtypes")
    private static final ImmutableShort2ObjMap EMPTY = new ImmutableShort2ObjMap(new Short2ObjHashMap<>());

    private final short[] keys;
    private final Object[] values;
    private final int size;
    private final boolean containsZero;

    private ImmutableShort2ObjMap(Short2ObjHashMap<V> map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new short[capacity + 1];
        values = new Object[capacity + 1];
        size = map.size();
        containsZero = map.containsKey((short) 0);
        map.forEach(this::fill);
    }

    public static <V> Short2ObjMap<V> empty() {
        return (Short2ObjMap<V>) EMPTY;
    }

    public static <V> Short2ObjMap<V> of(short[] keys, Object[] values) {
        Short2ObjHashMap<V> map = new Short2ObjHashMap<>(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], (V) values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableShort2ObjMap<>(map);
    }

    public static <V> Short2ObjMap<V> copyOf(Short2ObjMap<? extends V> map) {
        if (map instanceof ImmutableShort2ObjMap) {
            return (Short2ObjMap<V>) map;
        }
        return map.isEmpty() ? empty() : new ImmutableShort2ObjMap<>(new Short2ObjHashMap<>(map));
    }

    public static <V> Short2ObjMap<V> wrap(Short2ObjHashMap<V> map) {
        return map.isEmpty() ? empty() : new ImmutableShort2ObjMap<>(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public V get(short key) {
        short[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? (V) values[mask + 1] : null;
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            short k = keys[i];
            if (k == key) {
                return (V) values[i];
            }
            if (k == 0) {
                return null;
            }
        }
    }

    @Override
    public V getOrDefault(short key, V fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : (V) values[slot];
    }

    @Override
    public boolean containsKey(short key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(V value) {
        return !forEachWhile((_, v) -> !v.equals(value));
    }

    @Override
    public void forEach(ShortObjConsumer<? super V> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ShortObjPredicate<? super V> action) {
        short[] keys = this.keys;
        Object[] values = this.values;
        int capacity = keys.length - 1;
        if (containsZero && !action.test((short) 0, (V) values[capacity])) {
            return false;
        }
        for (int i = capacity - 1; i >= 0; i--) {
            short k = keys[i];
            if (k != 0 && !action.test(k, (V) values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public V put(short key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V putIfAbsent(short key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Short2ObjMap<? extends V> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(short key, ShortFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfPresent(short key, ShortObjFunction<? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V compute(short key, ShortObjFunction<? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V merge(short key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(ShortObjPredicate<? super V> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
        return StreamSupport.intStream(SlotSpliterator.ofShort(keys, containsZero ? keys.length - 1 : -1, size, keys,
                        Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public Stream<V> valueStream() {
        return StreamSupport.stream(SlotSpliterator.ofObj(keys, containsZero ? keys.length - 1 : -1, size, values,
                        Spliterator.NONNULL),
                false);
    }

    @Override
    public Short2ObjCursor<V> cursor() {
        return new Short2ObjCursor<V>() {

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
                short[] keys = ImmutableShort2ObjMap.this.keys;
                int p = pos - 1;
                if (p == keys.length - 1) {
                    if (containsZero) {
                        pos = p;
                        current = p;
                        return;
                    }
                    p--;
                }
                while (keys[p] == 0) {
                    p--;
                }
                pos = p;
                current = p;
            }

            @Override
            public short key() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return keys[current];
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
    public Map<Short, V> asMap() {
        return new Short2ObjMapView<>(this);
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

    private int find(short key) {
        short[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? mask + 1 : -1;
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            short k = keys[i];
            if (k == key) {
                return i;
            }
            if (k == 0) {
                return -1;
            }
        }
    }

    private void fill(short key, V value) {
        int mask = keys.length - 2;
        if (key == 0) {
            values[mask + 1] = value;
            return;
        }
        int i = Hashing.mix(key) & mask;
        while (keys[i] != 0) {
            i = (i + 1) & mask;
        }
        keys[i] = key;
        values[i] = value;
    }

}
