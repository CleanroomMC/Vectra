/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatFunction;
import com.cleanroommc.vectra.api.function.FloatObjConsumer;
import com.cleanroommc.vectra.api.function.FloatObjFunction;
import com.cleanroommc.vectra.api.function.FloatObjPredicate;
import com.cleanroommc.vectra.api.map.floats.Float2ObjCursor;
import com.cleanroommc.vectra.api.map.floats.Float2ObjMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.floats.Float2ObjHashMap;
import com.cleanroommc.vectra.view.floats.Float2ObjMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Spliterator;
import java.util.function.BiFunction;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

@SuppressWarnings("unchecked")
public final class ImmutableFloat2ObjMap<V> implements Float2ObjMap<V>, Immutable {

    @SuppressWarnings("rawtypes")
    private static final ImmutableFloat2ObjMap EMPTY = new ImmutableFloat2ObjMap(new Float2ObjHashMap<>());

    private final float[] keys;
    private final Object[] values;
    private final int size;
    private final boolean containsZero;

    private ImmutableFloat2ObjMap(Float2ObjHashMap<V> map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new float[capacity + 1];
        values = new Object[capacity + 1];
        size = map.size();
        containsZero = map.containsKey(0);
        map.forEach(this::fill);
    }

    public static <V> Float2ObjMap<V> empty() {
        return (Float2ObjMap<V>) EMPTY;
    }

    public static <V> Float2ObjMap<V> of(float[] keys, Object[] values) {
        Float2ObjHashMap<V> map = new Float2ObjHashMap<>(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], (V) values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableFloat2ObjMap<>(map);
    }

    public static <V> Float2ObjMap<V> copyOf(Float2ObjMap<? extends V> map) {
        if (map instanceof ImmutableFloat2ObjMap) {
            return (Float2ObjMap<V>) map;
        }
        return map.isEmpty() ? empty() : new ImmutableFloat2ObjMap<>(new Float2ObjHashMap<>(map));
    }

    public static <V> Float2ObjMap<V> wrap(Float2ObjHashMap<V> map) {
        return map.isEmpty() ? empty() : new ImmutableFloat2ObjMap<>(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public V get(float key) {
        float[] keys = this.keys;
        int mask = keys.length - 2;
        if (Float.floatToRawIntBits(key) == 0) {
            return containsZero ? (V) values[mask + 1] : null;
        }
        int bits = Float.floatToIntBits(key);
        int i = Hashing.mix(bits) & mask;
        float k = keys[i];

        // Most keys sit in their home slot, so test it ahead of the loop.
        if (Float.floatToRawIntBits(k) == bits) {
            return (V) values[i];
        }
        if (Float.floatToRawIntBits(k) == 0) {
            return null;
        }
        for (;;) {
            i = (i + 1) & mask;
            k = keys[i];
            if (Float.floatToRawIntBits(k) == bits) {
                return (V) values[i];
            }
            if (Float.floatToRawIntBits(k) == 0) {
                return null;
            }
        }
    }

    @Override
    public V getOrDefault(float key, V fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : (V) values[slot];
    }

    @Override
    public boolean containsKey(float key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(V value) {
        return !forEachWhile((_, v) -> !v.equals(value));
    }

    @Override
    public void forEach(FloatObjConsumer<? super V> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(FloatObjPredicate<? super V> action) {
        float[] keys = this.keys;
        Object[] values = this.values;
        int capacity = keys.length - 1;
        if (containsZero && !action.test(0, (V) values[capacity])) {
            return false;
        }
        for (int i = capacity - 1; i >= 0; i--) {
            float k = keys[i];
            if (Float.floatToRawIntBits(k) != 0 && !action.test(k, (V) values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public V put(float key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V putIfAbsent(float key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Float2ObjMap<? extends V> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(float key, FloatFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfPresent(float key, FloatObjFunction<? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V compute(float key, FloatObjFunction<? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V merge(float key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(FloatObjPredicate<? super V> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public DoubleStream keyStream() {
        return StreamSupport.doubleStream(SlotSpliterator.ofFloat(keys, containsZero ? keys.length - 1 : -1, size, keys,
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
    public Float2ObjCursor<V> cursor() {
        return new Float2ObjCursor<V>() {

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
                float[] keys = ImmutableFloat2ObjMap.this.keys;
                int p = pos - 1;
                if (p == keys.length - 1) {
                    if (containsZero) {
                        pos = p;
                        current = p;
                        return;
                    }
                    p--;
                }
                while (Float.floatToRawIntBits(keys[p]) == 0) {
                    p--;
                }
                pos = p;
                current = p;
            }

            @Override
            public float key() {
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
    public Map<Float, V> asMap() {
        return new Float2ObjMapView<>(this);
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

    private int find(float key) {
        float[] keys = this.keys;
        int mask = keys.length - 2;
        if (Float.floatToRawIntBits(key) == 0) {
            return containsZero ? mask + 1 : -1;
        }
        int bits = Float.floatToIntBits(key);
        int i = Hashing.mix(bits) & mask;
        float k = keys[i];

        // Most keys sit in their home slot, so test it ahead of the loop.
        if (Float.floatToRawIntBits(k) == bits) {
            return i;
        }
        if (Float.floatToRawIntBits(k) == 0) {
            return -1;
        }
        for (;;) {
            i = (i + 1) & mask;
            k = keys[i];
            if (Float.floatToRawIntBits(k) == bits) {
                return i;
            }
            if (Float.floatToRawIntBits(k) == 0) {
                return -1;
            }
        }
    }

    private void fill(float key, V value) {
        int mask = keys.length - 2;
        if (Float.floatToRawIntBits(key) == 0) {
            values[mask + 1] = value;
            return;
        }
        int i = Hashing.mix(key) & mask;
        while (Float.floatToRawIntBits(keys[i]) != 0) {
            i = (i + 1) & mask;
        }

        // Lookups compare raw bits, so every NaN is stored as the canonical one.
        keys[i] = Float.intBitsToFloat(Float.floatToIntBits(key));
        values[i] = value;
    }

}
