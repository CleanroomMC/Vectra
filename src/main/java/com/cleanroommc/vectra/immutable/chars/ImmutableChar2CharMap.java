/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharCharConsumer;
import com.cleanroommc.vectra.api.function.CharCharPredicate;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.map.chars.Char2CharCursor;
import com.cleanroommc.vectra.api.map.chars.Char2CharMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.chars.Char2CharHashMap;
import com.cleanroommc.vectra.view.chars.Char2CharMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public final class ImmutableChar2CharMap implements Char2CharMap, Immutable {

    private static final Char2CharMap EMPTY = new ImmutableChar2CharMap(new Char2CharHashMap());

    private final char[] keys;
    private final char[] values;
    private final int size;
    private final boolean containsZero;

    private ImmutableChar2CharMap(Char2CharHashMap map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new char[capacity + 1];
        values = new char[capacity + 1];
        size = map.size();
        containsZero = map.containsKey((char) 0);
        map.forEach(this::fill);
    }

    public static Char2CharMap empty() {
        return EMPTY;
    }

    public static Char2CharMap of(char[] keysAndValues) {
        if ((keysAndValues.length & 1) != 0) {
            throw new IllegalArgumentException("Odd number of keys and values: " + keysAndValues.length);
        }
        if (keysAndValues.length == 0) {
            return EMPTY;
        }
        Char2CharHashMap map = new Char2CharHashMap(keysAndValues.length >> 1);
        for (int i = 0; i < keysAndValues.length; i += 2) {
            map.put(keysAndValues[i], keysAndValues[i + 1]);
            if (map.size() == i >> 1) {
                throw new IllegalArgumentException("Duplicate key: " + keysAndValues[i]);
            }
        }
        return new ImmutableChar2CharMap(map);
    }

    public static Char2CharMap copyOf(Char2CharMap map) {
        if (map instanceof ImmutableChar2CharMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableChar2CharMap(new Char2CharHashMap(map));
    }

    public static Char2CharMap wrap(Char2CharHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableChar2CharMap(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public char get(char key) {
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
    public char getOrDefault(char key, char fallback) {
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
    public boolean containsValue(char value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public void forEach(CharCharConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(CharCharPredicate action) {
        char[] keys = this.keys;
        char[] values = this.values;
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
    public char put(char key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char putIfAbsent(char key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Char2CharMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(char key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAdd(char key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char updateAndGet(char key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndUpdate(char key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(char key, CharUnaryOperator mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfPresent(char key, CharBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char merge(char key, char value, CharBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(CharCharPredicate filter) {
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
        return StreamSupport.intStream(SlotSpliterator.ofChar(keys, containsZero ? keys.length - 1 : -1, size, values,
                        Spliterator.NONNULL),
                false);
    }

    @Override
    public Char2CharCursor cursor() {
        return new Char2CharCursor() {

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
                char[] keys = ImmutableChar2CharMap.this.keys;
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
    public Map<Character, Character> asMap() {
        return new Char2CharMapView(this);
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

    private void fill(char key, char value) {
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
