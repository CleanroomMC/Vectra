/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.floats;

import com.cleanroommc.vectra.api.map.floats.Float2CharCursor;
import com.cleanroommc.vectra.api.map.floats.Float2CharMap;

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

public final class Float2CharMapView extends AbstractMap<Float, Character> {

    private final Float2CharMap map;
    private final BiFunction<Float, Character, Character> put;
    private final Function<Float, Character> remove;

    /**
     * Removes a key in one atomic step if it has the given value. Only concurrent maps set this.
     */
    private final BiPredicate<Float, Character> removeEntry;

    public Float2CharMapView(Float2CharMap map) {
        this(map, null, null, null);
    }

    public Float2CharMapView(Float2CharMap map, BiFunction<Float, Character, Character> put,
            Function<Float, Character> remove) {
        this(map, put, remove, null);
    }

    public Float2CharMapView(Float2CharMap map, BiFunction<Float, Character, Character> put,
            Function<Float, Character> remove, BiPredicate<Float, Character> removeEntry) {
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
        return key instanceof Float k && map.containsKey(k);
    }

    @Override
    public boolean containsValue(Object value) {
        return value instanceof Character v && map.containsValue(v);
    }

    @Override
    public Character get(Object key) {
        if (key instanceof Float k) {
            OptionalInt value = map.getOptional(k);
            return value.isPresent() ? (char) value.getAsInt() : null;
        }
        return null;
    }

    @Override
    public Character put(Float key, Character value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        if (put != null) {
            return put.apply(key, value);
        }
        boolean present = map.containsKey(key);
        char old = map.put(key, value);
        return present ? old : null;
    }

    @Override
    public Character remove(Object key) {
        if (key instanceof Float k) {
            if (remove != null) {
                return remove.apply(k);
            }
            boolean present = map.containsKey(k);
            char old = map.remove(k);
            return present ? old : null;
        }
        return null;
    }

    @Override
    public boolean remove(Object key, Object value) {
        if (removeEntry != null) {
            return key instanceof Float k && value instanceof Character v && removeEntry.test(k, v);
        }
        return containsEntry(key, value) && remove(key) != null;
    }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public Set<Entry<Float, Character>> entrySet() {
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
                return o instanceof Entry<?, ?> e && Float2CharMapView.this.remove(e.getKey(), e.getValue());
            }

            @Override
            public void clear() {
                map.clear();
            }

            @Override
            public Iterator<Entry<Float, Character>> iterator() {
                Float2CharCursor cursor = map.cursor();
                return new Iterator<>() {

                    @Override
                    public boolean hasNext() {
                        return cursor.hasNext();
                    }

                    @Override
                    public Entry<Float, Character> next() {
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
        return key instanceof Float k && value instanceof Character v && map.getOrDefault(k, (char) (~v)) == v;
    }

}
