/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.ShortCharConsumer;
import com.cleanroommc.vectra.api.function.ShortCharPredicate;
import com.cleanroommc.vectra.api.function.ShortCharToCharFunction;
import com.cleanroommc.vectra.api.function.ShortToCharFunction;
import com.cleanroommc.vectra.api.map.shorts.Short2CharCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2CharMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.shorts.Short2CharHashMap;
import com.cleanroommc.vectra.view.shorts.Short2CharMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public final class ImmutableShort2CharMap implements Short2CharMap, Immutable {

    private static final Short2CharMap EMPTY = new ImmutableShort2CharMap(new Short2CharHashMap());

    private final short[] keys;
    private final char[] values;
    private final int size;
    private final boolean containsZero;

    private ImmutableShort2CharMap(Short2CharHashMap map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new short[capacity + 1];
        values = new char[capacity + 1];
        size = map.size();
        containsZero = map.containsKey((short) 0);
        map.forEach(this::fill);
    }

    public static Short2CharMap empty() {
        return EMPTY;
    }

    public static Short2CharMap of(short[] keys, char[] values) {
        Short2CharHashMap map = new Short2CharHashMap(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableShort2CharMap(map);
    }

    public static Short2CharMap copyOf(Short2CharMap map) {
        if (map instanceof ImmutableShort2CharMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableShort2CharMap(new Short2CharHashMap(map));
    }

    public static Short2CharMap wrap(Short2CharHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableShort2CharMap(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public char get(short key) {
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
    public char getOrDefault(short key, char fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : values[slot];
    }

    @Override
    public OptionalInt getOptional(short key) {
        int slot = find(key);
        return slot < 0 ? OptionalInt.empty() : OptionalInt.of(values[slot]);
    }

    @Override
    public boolean containsKey(short key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(char value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public void forEach(ShortCharConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ShortCharPredicate action) {
        short[] keys = this.keys;
        char[] values = this.values;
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
    public char put(short key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char putIfAbsent(short key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Short2CharMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(short key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAdd(short key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char updateAndGet(short key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndUpdate(short key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(short key, ShortToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfPresent(short key, ShortCharToCharFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char merge(short key, char value, CharBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(ShortCharPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
        return StreamSupport.intStream(SlotSpliterator.ofShort(keys, containsZero ? keys.length - 1 : -1, size, keys,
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
    public Short2CharCursor cursor() {
        return new Short2CharCursor() {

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
                short[] keys = ImmutableShort2CharMap.this.keys;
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
    public Map<Short, Character> asMap() {
        return new Short2CharMapView(this);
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

    private void fill(short key, char value) {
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
