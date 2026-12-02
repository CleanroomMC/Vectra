/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.chars;

import com.cleanroommc.vectra.api.map.chars.Char2ShortCursor;
import com.cleanroommc.vectra.api.map.chars.Char2ShortMap;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;

public final class Char2ShortMapView extends AbstractMap<Character, Short> {

    private final Char2ShortMap map;
    private final BiFunction<Character, Short, Short> put;
    private final Function<Character, Short> remove;

    /**
     * Removes a key in one atomic step if it has the given value. Only concurrent maps set this.
     */
    private final BiPredicate<Character, Short> removeEntry;

    public Char2ShortMapView(Char2ShortMap map) {
        this(map, null, null, null);
    }

    public Char2ShortMapView(Char2ShortMap map, BiFunction<Character, Short, Short> put,
            Function<Character, Short> remove) {
        this(map, put, remove, null);
    }

    public Char2ShortMapView(Char2ShortMap map, BiFunction<Character, Short, Short> put,
            Function<Character, Short> remove, BiPredicate<Character, Short> removeEntry) {
        this.map = map;
        this.put = put;
        this.remove = remove;
        this.removeEntry = removeEntry;
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public boolean containsKey(Object key) {
        return key instanceof Character k && map.containsKey(k);
    }

    @Override
    public boolean containsValue(Object value) {
        return value instanceof Short v && map.containsValue(v);
    }

    @Override
    public Short get(Object key) {
        if (key instanceof Character k) {
            OptionalInt value = map.getOptional(k);
            return value.isPresent() ? (short) value.getAsInt() : null;
        }
        return null;
    }

    @Override
    public Short put(Character key, Short value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        if (put != null) {
            return put.apply(key, value);
        }
        boolean present = map.containsKey(key);
        short old = map.put(key, value);
        return present ? old : null;
    }

    @Override
    public Short remove(Object key) {
        if (key instanceof Character k) {
            if (remove != null) {
                return remove.apply(k);
            }
            boolean present = map.containsKey(k);
            short old = map.remove(k);
            return present ? old : null;
        }
        return null;
    }

    @Override
    public boolean remove(Object key, Object value) {
        if (removeEntry != null) {
            return key instanceof Character k && value instanceof Short v && removeEntry.test(k, v);
        }
        return containsEntry(key, value) && remove(key) != null;
    }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public Set<Entry<Character, Short>> entrySet() {
        return new AbstractSet<>() {

            @Override
            public int size() {
                return map.size();
            }

            @Override
            public boolean contains(Object o) {
                return o instanceof Entry<?, ?> e && containsEntry(e.getKey(), e.getValue());
            }

            @Override
            public boolean remove(Object o) {
                return o instanceof Entry<?, ?> e && Char2ShortMapView.this.remove(e.getKey(), e.getValue());
            }

            @Override
            public void clear() {
                map.clear();
            }

            @Override
            public Iterator<Entry<Character, Short>> iterator() {
                Char2ShortCursor cursor = map.cursor();
                return new Iterator<>() {

                    @Override
                    public boolean hasNext() {
                        return cursor.hasNext();
                    }

                    @Override
                    public Entry<Character, Short> next() {
                        cursor.next();
                        return Map.entry(cursor.key(), cursor.value());
                    }

                    @Override
                    public void remove() {
                        cursor.remove();
                    }

                };
            }

        };
    }

    private boolean containsEntry(Object key, Object value) {
        return key instanceof Character k && value instanceof Short v && map.getOrDefault(k, (short) (~v)) == v;
    }

}
