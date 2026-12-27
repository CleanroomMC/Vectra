/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.FloatCharConsumer;
import com.cleanroommc.vectra.api.function.FloatCharPredicate;
import com.cleanroommc.vectra.api.function.FloatCharToCharFunction;
import com.cleanroommc.vectra.api.function.FloatToCharFunction;
import com.cleanroommc.vectra.api.map.floats.Float2CharCursor;
import com.cleanroommc.vectra.api.map.floats.Float2CharMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.floats.Float2CharHashMap;
import com.cleanroommc.vectra.view.floats.Float2CharMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public final class ImmutableFloat2CharMap implements Float2CharMap, Immutable {

    private static final Float2CharMap EMPTY = new ImmutableFloat2CharMap(new Float2CharHashMap());

    private final float[] keys;
    private final char[] values;
    private final int size;
    private final boolean containsZero;

    private ImmutableFloat2CharMap(Float2CharHashMap map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new float[capacity + 1];
        values = new char[capacity + 1];
        size = map.size();
        containsZero = map.containsKey(0);
        map.forEach(this::fill);
    }

    public static Float2CharMap empty() {
        return EMPTY;
    }

    public static Float2CharMap of(float[] keys, char[] values) {
        Float2CharHashMap map = new Float2CharHashMap(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableFloat2CharMap(map);
    }

    public static Float2CharMap copyOf(Float2CharMap map) {
        if (map instanceof ImmutableFloat2CharMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableFloat2CharMap(new Float2CharHashMap(map));
    }

    public static Float2CharMap wrap(Float2CharHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableFloat2CharMap(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public char get(float key) {
        float[] keys = this.keys;
        int mask = keys.length - 2;
        if (Float.floatToRawIntBits(key) == 0) {
            return containsZero ? values[mask + 1] : 0;
        }
        int bits = Float.floatToIntBits(key);
        int i = Hashing.mix(bits) & mask;
        float k = keys[i];

        // Most keys sit in their home slot, so test it ahead of the loop.
        if (Float.floatToRawIntBits(k) == bits) {
            return values[i];
        }
        if (Float.floatToRawIntBits(k) == 0) {
            return 0;
        }
        for (;;) {
            i = (i + 1) & mask;
            k = keys[i];
            if (Float.floatToRawIntBits(k) == bits) {
                return values[i];
            }
            if (Float.floatToRawIntBits(k) == 0) {
                return 0;
            }
        }
    }

    @Override
    public char getOrDefault(float key, char fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : values[slot];
    }

    @Override
    public OptionalInt getOptional(float key) {
        int slot = find(key);
        return slot < 0 ? OptionalInt.empty() : OptionalInt.of(values[slot]);
    }

    @Override
    public boolean containsKey(float key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(char value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public void forEach(FloatCharConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(FloatCharPredicate action) {
        float[] keys = this.keys;
        char[] values = this.values;
        int capacity = keys.length - 1;
        if (containsZero && !action.test(0, values[capacity])) {
            return false;
        }
        for (int i = capacity - 1; i >= 0; i--) {
            float k = keys[i];
            if (Float.floatToRawIntBits(k) != 0 && !action.test(k, values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public char put(float key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char putIfAbsent(float key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Float2CharMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(float key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAdd(float key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char updateAndGet(float key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndUpdate(float key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(float key, FloatToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfPresent(float key, FloatCharToCharFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char merge(float key, char value, CharBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(FloatCharPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public DoubleStream keyStream() {
        return StreamSupport.doubleStream(SlotSpliterator.ofFloat(keys, containsZero ? keys.length - 1 : -1, size, keys,
                        Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public IntStream valueStream() {
        return StreamSupport.intStream(SlotSpliterator.ofChar(keys, containsZero ? keys.length - 1 : -1, size, values,
                        Spliterator.NONNULL),
                false);
    }

    @Override
    public Float2CharCursor cursor() {
        return new Float2CharCursor() {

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
                float[] keys = ImmutableFloat2CharMap.this.keys;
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
    public Map<Float, Character> asMap() {
        return new Float2CharMapView(this);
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

    private void fill(float key, char value) {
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
