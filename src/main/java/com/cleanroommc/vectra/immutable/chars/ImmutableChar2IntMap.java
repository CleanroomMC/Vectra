/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharIntConsumer;
import com.cleanroommc.vectra.api.function.CharIntPredicate;
import com.cleanroommc.vectra.api.function.CharIntToIntFunction;
import com.cleanroommc.vectra.api.function.CharToIntFunction;
import com.cleanroommc.vectra.api.map.chars.Char2IntCursor;
import com.cleanroommc.vectra.api.map.chars.Char2IntMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.chars.Char2IntHashMap;
import com.cleanroommc.vectra.view.chars.Char2IntMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public final class ImmutableChar2IntMap implements Char2IntMap, Immutable {

    private static final Char2IntMap EMPTY = new ImmutableChar2IntMap(new Char2IntHashMap());

    private final char[] keys;
    private final int[] values;
    private final int size;
    private final boolean containsZero;

    private ImmutableChar2IntMap(Char2IntHashMap map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new char[capacity + 1];
        values = new int[capacity + 1];
        size = map.size();
        containsZero = map.containsKey((char) 0);
        map.forEach(this::fill);
    }

    public static Char2IntMap empty() {
        return EMPTY;
    }

    public static Char2IntMap of(char[] keys, int[] values) {
        Char2IntHashMap map = new Char2IntHashMap(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableChar2IntMap(map);
    }

    public static Char2IntMap copyOf(Char2IntMap map) {
        if (map instanceof ImmutableChar2IntMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableChar2IntMap(new Char2IntHashMap(map));
    }

    public static Char2IntMap wrap(Char2IntHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableChar2IntMap(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public int get(char key) {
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
    public int getOrDefault(char key, int fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : values[slot];
    }

    @Override
    public OptionalInt getOptional(char key) {
        int slot = find(key);
        return slot < 0 ? OptionalInt.empty() : OptionalInt.of(values[slot]);
    }

    @Override
    public boolean containsKey(char key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(int value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public void forEach(CharIntConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(CharIntPredicate action) {
        char[] keys = this.keys;
        int[] values = this.values;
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
    public int put(char key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int putIfAbsent(char key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Char2IntMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(char key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAdd(char key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int updateAndGet(char key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndUpdate(char key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(char key, CharToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfPresent(char key, CharIntToIntFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int merge(char key, int value, IntBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(CharIntPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
        return StreamSupport.intStream(SlotSpliterator.ofChar(keys, containsZero ? keys.length - 1 : -1, size, keys,
                        Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public IntStream valueStream() {
        return StreamSupport.intStream(SlotSpliterator.ofInt(keys, containsZero ? keys.length - 1 : -1, size, values,
                        Spliterator.NONNULL),
                false);
    }

    @Override
    public Char2IntCursor cursor() {
        return new Char2IntCursor() {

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
                char[] keys = ImmutableChar2IntMap.this.keys;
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
    public Map<Character, Integer> asMap() {
        return new Char2IntMapView(this);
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

    private void fill(char key, int value) {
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
