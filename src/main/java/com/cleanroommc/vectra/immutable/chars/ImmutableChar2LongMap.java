/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharLongConsumer;
import com.cleanroommc.vectra.api.function.CharLongPredicate;
import com.cleanroommc.vectra.api.function.CharLongToLongFunction;
import com.cleanroommc.vectra.api.function.CharToLongFunction;
import com.cleanroommc.vectra.api.map.chars.Char2LongCursor;
import com.cleanroommc.vectra.api.map.chars.Char2LongMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.chars.Char2LongHashMap;
import com.cleanroommc.vectra.view.chars.Char2LongMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalLong;
import java.util.Spliterator;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.StreamSupport;

public final class ImmutableChar2LongMap implements Char2LongMap, Immutable {

    private static final Char2LongMap EMPTY = new ImmutableChar2LongMap(new Char2LongHashMap());

    private final char[] keys;
    private final long[] values;
    private final int size;
    private final boolean containsZero;

    private ImmutableChar2LongMap(Char2LongHashMap map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new char[capacity + 1];
        values = new long[capacity + 1];
        size = map.size();
        containsZero = map.containsKey((char) 0);
        map.forEach(this::fill);
    }

    public static Char2LongMap empty() {
        return EMPTY;
    }

    public static Char2LongMap of(char[] keys, long[] values) {
        Char2LongHashMap map = new Char2LongHashMap(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableChar2LongMap(map);
    }

    public static Char2LongMap copyOf(Char2LongMap map) {
        if (map instanceof ImmutableChar2LongMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableChar2LongMap(new Char2LongHashMap(map));
    }

    public static Char2LongMap wrap(Char2LongHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableChar2LongMap(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public long get(char key) {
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
    public long getOrDefault(char key, long fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : values[slot];
    }

    @Override
    public OptionalLong getOptional(char key) {
        int slot = find(key);
        return slot < 0 ? OptionalLong.empty() : OptionalLong.of(values[slot]);
    }

    @Override
    public boolean containsKey(char key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(long value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public void forEach(CharLongConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(CharLongPredicate action) {
        char[] keys = this.keys;
        long[] values = this.values;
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
    public long put(char key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long putIfAbsent(char key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Char2LongMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(char key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAdd(char key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long updateAndGet(char key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndUpdate(char key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(char key, CharToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfPresent(char key, CharLongToLongFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long merge(char key, long value, LongBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(CharLongPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
        return StreamSupport.intStream(SlotSpliterator.ofChar(keys, containsZero ? keys.length - 1 : -1, size, keys,
                        Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public LongStream valueStream() {
        return StreamSupport.longStream(SlotSpliterator.ofLong(keys, containsZero ? keys.length - 1 : -1, size, values,
                        Spliterator.NONNULL),
                false);
    }

    @Override
    public Char2LongCursor cursor() {
        return new Char2LongCursor() {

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
                char[] keys = ImmutableChar2LongMap.this.keys;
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
            public long value() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return values[current];
            }

            @Override
            public void value(long value) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Character, Long> asMap() {
        return new Char2LongMapView(this);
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

    private void fill(char key, long value) {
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
