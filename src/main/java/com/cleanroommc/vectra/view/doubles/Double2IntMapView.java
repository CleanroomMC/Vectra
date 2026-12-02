/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.doubles;

import com.cleanroommc.vectra.api.map.doubles.Double2IntCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2IntMap;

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

public final class Double2IntMapView extends AbstractMap<Double, Integer> {

    private final Double2IntMap map;
    private final BiFunction<Double, Integer, Integer> put;
    private final Function<Double, Integer> remove;

    /**
     * Removes a key in one atomic step if it has the given value. Only concurrent maps set this.
     */
    private final BiPredicate<Double, Integer> removeEntry;

    public Double2IntMapView(Double2IntMap map) {
        this(map, null, null, null);
    }

    public Double2IntMapView(Double2IntMap map, BiFunction<Double, Integer, Integer> put,
            Function<Double, Integer> remove) {
        this(map, put, remove, null);
    }

    public Double2IntMapView(Double2IntMap map, BiFunction<Double, Integer, Integer> put,
            Function<Double, Integer> remove, BiPredicate<Double, Integer> removeEntry) {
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
        return key instanceof Double k && map.containsKey(k);
    }

    @Override
    public boolean containsValue(Object value) {
        return value instanceof Integer v && map.containsValue(v);
    }

    @Override
    public Integer get(Object key) {
        if (key instanceof Double k) {
            OptionalInt value = map.getOptional(k);
            return value.isPresent() ? value.getAsInt() : null;
        }
        return null;
    }

    @Override
    public Integer put(Double key, Integer value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        if (put != null) {
            return put.apply(key, value);
        }
        boolean present = map.containsKey(key);
        int old = map.put(key, value);
        return present ? old : null;
    }

    @Override
    public Integer remove(Object key) {
        if (key instanceof Double k) {
            if (remove != null) {
                return remove.apply(k);
            }
            boolean present = map.containsKey(k);
            int old = map.remove(k);
            return present ? old : null;
        }
        return null;
    }

    @Override
    public boolean remove(Object key, Object value) {
        if (removeEntry != null) {
            return key instanceof Double k && value instanceof Integer v && removeEntry.test(k, v);
        }
        return containsEntry(key, value) && remove(key) != null;
    }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public Set<Entry<Double, Integer>> entrySet() {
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
                return o instanceof Entry<?, ?> e && Double2IntMapView.this.remove(e.getKey(), e.getValue());
            }

            @Override
            public void clear() {
                map.clear();
            }

            @Override
            public Iterator<Entry<Double, Integer>> iterator() {
                Double2IntCursor cursor = map.cursor();
                return new Iterator<>() {

                    @Override
                    public boolean hasNext() {
                        return cursor.hasNext();
                    }

                    @Override
                    public Entry<Double, Integer> next() {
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
        return key instanceof Double k && value instanceof Integer v && map.getOrDefault(k, ~v) == v;
    }

}
