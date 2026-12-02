/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.shorts;

import com.cleanroommc.vectra.api.map.shorts.Short2DoubleCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2DoubleMap;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;

public final class Short2DoubleMapView extends AbstractMap<Short, Double> {

    private final Short2DoubleMap map;
    private final BiFunction<Short, Double, Double> put;
    private final Function<Short, Double> remove;

    /**
     * Removes a key in one atomic step if it has the given value. Only concurrent maps set this.
     */
    private final BiPredicate<Short, Double> removeEntry;

    public Short2DoubleMapView(Short2DoubleMap map) {
        this(map, null, null, null);
    }

    public Short2DoubleMapView(Short2DoubleMap map, BiFunction<Short, Double, Double> put,
            Function<Short, Double> remove) {
        this(map, put, remove, null);
    }

    public Short2DoubleMapView(Short2DoubleMap map, BiFunction<Short, Double, Double> put,
            Function<Short, Double> remove, BiPredicate<Short, Double> removeEntry) {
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
        return key instanceof Short k && map.containsKey(k);
    }

    @Override
    public boolean containsValue(Object value) {
        return value instanceof Double v && map.containsValue(v);
    }

    @Override
    public Double get(Object key) {
        if (key instanceof Short k) {
            OptionalDouble value = map.getOptional(k);
            return value.isPresent() ? value.getAsDouble() : null;
        }
        return null;
    }

    @Override
    public Double put(Short key, Double value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        if (put != null) {
            return put.apply(key, value);
        }
        boolean present = map.containsKey(key);
        double old = map.put(key, value);
        return present ? old : null;
    }

    @Override
    public Double remove(Object key) {
        if (key instanceof Short k) {
            if (remove != null) {
                return remove.apply(k);
            }
            boolean present = map.containsKey(k);
            double old = map.remove(k);
            return present ? old : null;
        }
        return null;
    }

    @Override
    public boolean remove(Object key, Object value) {
        if (removeEntry != null) {
            return key instanceof Short k && value instanceof Double v && removeEntry.test(k, v);
        }
        return containsEntry(key, value) && remove(key) != null;
    }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public Set<Entry<Short, Double>> entrySet() {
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
                return o instanceof Entry<?, ?> e && Short2DoubleMapView.this.remove(e.getKey(), e.getValue());
            }

            @Override
            public void clear() {
                map.clear();
            }

            @Override
            public Iterator<Entry<Short, Double>> iterator() {
                Short2DoubleCursor cursor = map.cursor();
                return new Iterator<>() {

                    @Override
                    public boolean hasNext() {
                        return cursor.hasNext();
                    }

                    @Override
                    public Entry<Short, Double> next() {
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
        return key instanceof Short k && value instanceof Double v && map.containsKey(k) && map.get(k) == v;
    }

}
