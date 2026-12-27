/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.function.ShortFloatConsumer;
import com.cleanroommc.vectra.api.function.ShortFloatPredicate;
import com.cleanroommc.vectra.api.function.ShortFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.ShortToFloatFunction;
import com.cleanroommc.vectra.api.map.shorts.Short2FloatCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2FloatMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.shorts.Short2FloatHashMap;
import com.cleanroommc.vectra.view.shorts.Short2FloatMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalDouble;
import java.util.Spliterator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public final class ImmutableShort2FloatMap implements Short2FloatMap, Immutable {

    private static final Short2FloatMap EMPTY = new ImmutableShort2FloatMap(new Short2FloatHashMap());

    private final short[] keys;
    private final float[] values;
    private final int size;
    private final boolean containsZero;

    private ImmutableShort2FloatMap(Short2FloatHashMap map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new short[capacity + 1];
        values = new float[capacity + 1];
        size = map.size();
        containsZero = map.containsKey((short) 0);
        map.forEach(this::fill);
    }

    public static Short2FloatMap empty() {
        return EMPTY;
    }

    public static Short2FloatMap of(short[] keys, float[] values) {
        Short2FloatHashMap map = new Short2FloatHashMap(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableShort2FloatMap(map);
    }

    public static Short2FloatMap copyOf(Short2FloatMap map) {
        if (map instanceof ImmutableShort2FloatMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableShort2FloatMap(new Short2FloatHashMap(map));
    }

    public static Short2FloatMap wrap(Short2FloatHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableShort2FloatMap(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public float get(short key) {
        short[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? values[mask + 1] : 0;
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            short k = keys[i];
            if (k == key) {
                return values[i];
            }
            if (k == 0) {
                return 0;
            }
        }
    }

    @Override
    public float getOrDefault(short key, float fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : values[slot];
    }

    @Override
    public OptionalDouble getOptional(short key) {
        int slot = find(key);
        return slot < 0 ? OptionalDouble.empty() : OptionalDouble.of(values[slot]);
    }

    @Override
    public boolean containsKey(short key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(float value) {
        return !forEachWhile((_, v) -> Float.floatToIntBits(v) != Float.floatToIntBits(value));
    }

    @Override
    public void forEach(ShortFloatConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ShortFloatPredicate action) {
        short[] keys = this.keys;
        float[] values = this.values;
        int capacity = keys.length - 1;
        if (containsZero && !action.test((short) 0, values[capacity])) {
            return false;
        }
        for (int i = capacity - 1; i >= 0; i--) {
            short k = keys[i];
            if (k != 0 && !action.test(k, values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public float put(short key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float putIfAbsent(short key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Short2FloatMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(short key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAdd(short key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float updateAndGet(short key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndUpdate(short key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(short key, ShortToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfPresent(short key, ShortFloatToFloatFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float merge(short key, float value, FloatBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(ShortFloatPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
        return StreamSupport.intStream(SlotSpliterator.ofShort(keys, containsZero ? keys.length - 1 : -1, size, keys,
                        Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public DoubleStream valueStream() {
        return StreamSupport.doubleStream(SlotSpliterator.ofFloat(keys, containsZero ? keys.length - 1 : -1, size,
                        values, Spliterator.NONNULL),
                false);
    }

    @Override
    public Short2FloatCursor cursor() {
        return new Short2FloatCursor() {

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
                short[] keys = ImmutableShort2FloatMap.this.keys;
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
    public Map<Short, Float> asMap() {
        return new Short2FloatMapView(this);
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

    /**
     * Returns the slot holding {@code key}, or {@code -1}.
     */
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

    private void fill(short key, float value) {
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
