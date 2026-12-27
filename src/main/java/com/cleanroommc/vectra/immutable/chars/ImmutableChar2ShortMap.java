/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharShortConsumer;
import com.cleanroommc.vectra.api.function.CharShortPredicate;
import com.cleanroommc.vectra.api.function.CharShortToShortFunction;
import com.cleanroommc.vectra.api.function.CharToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.chars.Char2ShortCursor;
import com.cleanroommc.vectra.api.map.chars.Char2ShortMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.chars.Char2ShortHashMap;
import com.cleanroommc.vectra.view.chars.Char2ShortMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public final class ImmutableChar2ShortMap implements Char2ShortMap, Immutable {

    private static final Char2ShortMap EMPTY = new ImmutableChar2ShortMap(new Char2ShortHashMap());

    private final char[] keys;
    private final short[] values;
    private final int size;
    private final boolean containsZero;

    private ImmutableChar2ShortMap(Char2ShortHashMap map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new char[capacity + 1];
        values = new short[capacity + 1];
        size = map.size();
        containsZero = map.containsKey((char) 0);
        map.forEach(this::fill);
    }

    public static Char2ShortMap empty() {
        return EMPTY;
    }

    public static Char2ShortMap of(char[] keys, short[] values) {
        Char2ShortHashMap map = new Char2ShortHashMap(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableChar2ShortMap(map);
    }

    public static Char2ShortMap copyOf(Char2ShortMap map) {
        if (map instanceof ImmutableChar2ShortMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableChar2ShortMap(new Char2ShortHashMap(map));
    }

    public static Char2ShortMap wrap(Char2ShortHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableChar2ShortMap(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public short get(char key) {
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
    public short getOrDefault(char key, short fallback) {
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
    public boolean containsValue(short value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public void forEach(CharShortConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(CharShortPredicate action) {
        char[] keys = this.keys;
        short[] values = this.values;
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
    public short put(char key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short putIfAbsent(char key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Char2ShortMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(char key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAdd(char key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short updateAndGet(char key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndUpdate(char key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(char key, CharToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfPresent(char key, CharShortToShortFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short merge(char key, short value, ShortBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(CharShortPredicate filter) {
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
        return StreamSupport.intStream(SlotSpliterator.ofShort(keys, containsZero ? keys.length - 1 : -1, size, values,
                        Spliterator.NONNULL),
                false);
    }

    @Override
    public Char2ShortCursor cursor() {
        return new Char2ShortCursor() {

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
                char[] keys = ImmutableChar2ShortMap.this.keys;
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
            public short value() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return values[current];
            }

            @Override
            public void value(short value) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Character, Short> asMap() {
        return new Char2ShortMapView(this);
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

    private void fill(char key, short value) {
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
