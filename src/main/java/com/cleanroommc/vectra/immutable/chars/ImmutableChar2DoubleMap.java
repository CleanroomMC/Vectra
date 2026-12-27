/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharDoubleConsumer;
import com.cleanroommc.vectra.api.function.CharDoublePredicate;
import com.cleanroommc.vectra.api.function.CharDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.function.CharToDoubleFunction;
import com.cleanroommc.vectra.api.map.chars.Char2DoubleCursor;
import com.cleanroommc.vectra.api.map.chars.Char2DoubleMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.chars.Char2DoubleHashMap;
import com.cleanroommc.vectra.view.chars.Char2DoubleMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalDouble;
import java.util.Spliterator;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public final class ImmutableChar2DoubleMap implements Char2DoubleMap, Immutable {

    private static final Char2DoubleMap EMPTY = new ImmutableChar2DoubleMap(new Char2DoubleHashMap());

    private final char[] keys;
    private final double[] values;
    private final int size;
    private final boolean containsZero;

    private ImmutableChar2DoubleMap(Char2DoubleHashMap map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new char[capacity + 1];
        values = new double[capacity + 1];
        size = map.size();
        containsZero = map.containsKey((char) 0);
        map.forEach(this::fill);
    }

    public static Char2DoubleMap empty() {
        return EMPTY;
    }

    public static Char2DoubleMap of(char[] keys, double[] values) {
        Char2DoubleHashMap map = new Char2DoubleHashMap(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableChar2DoubleMap(map);
    }

    public static Char2DoubleMap copyOf(Char2DoubleMap map) {
        if (map instanceof ImmutableChar2DoubleMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableChar2DoubleMap(new Char2DoubleHashMap(map));
    }

    public static Char2DoubleMap wrap(Char2DoubleHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableChar2DoubleMap(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public double get(char key) {
        char[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? values[mask + 1] : 0;
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            char k = keys[i];
            if (k == key) {
                return values[i];
            }
            if (k == 0) {
                return 0;
            }
        }
    }

    @Override
    public double getOrDefault(char key, double fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : values[slot];
    }

    @Override
    public OptionalDouble getOptional(char key) {
        int slot = find(key);
        return slot < 0 ? OptionalDouble.empty() : OptionalDouble.of(values[slot]);
    }

    @Override
    public boolean containsKey(char key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(double value) {
        return !forEachWhile((_, v) -> Double.doubleToLongBits(v) != Double.doubleToLongBits(value));
    }

    @Override
    public void forEach(CharDoubleConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(CharDoublePredicate action) {
        char[] keys = this.keys;
        double[] values = this.values;
        int capacity = keys.length - 1;
        if (containsZero && !action.test((char) 0, values[capacity])) {
            return false;
        }
        for (int i = capacity - 1; i >= 0; i--) {
            char k = keys[i];
            if (k != 0 && !action.test(k, values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public double put(char key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double putIfAbsent(char key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Char2DoubleMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(char key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndAdd(char key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double updateAndGet(char key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndUpdate(char key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(char key, CharToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfPresent(char key, CharDoubleToDoubleFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double merge(char key, double value, DoubleBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(CharDoublePredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
        return StreamSupport.intStream(SlotSpliterator.ofChar(keys, containsZero ? keys.length - 1 : -1, size, keys,
                        Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public DoubleStream valueStream() {
        return StreamSupport.doubleStream(SlotSpliterator.ofDouble(keys, containsZero ? keys.length - 1 : -1, size,
                        values, Spliterator.NONNULL),
                false);
    }

    @Override
    public Char2DoubleCursor cursor() {
        return new Char2DoubleCursor() {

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
                char[] keys = ImmutableChar2DoubleMap.this.keys;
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
            public char key() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return keys[current];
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
    public Map<Character, Double> asMap() {
        return new Char2DoubleMapView(this);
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
    private int find(char key) {
        char[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? mask + 1 : -1;
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            char k = keys[i];
            if (k == key) {
                return i;
            }
            if (k == 0) {
                return -1;
            }
        }
    }

    private void fill(char key, double value) {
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
