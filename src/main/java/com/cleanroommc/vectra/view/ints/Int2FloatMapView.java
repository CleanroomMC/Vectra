/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.ints;

import com.cleanroommc.vectra.api.map.ints.Int2FloatCursor;
import com.cleanroommc.vectra.api.map.ints.Int2FloatMap;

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

public final class Int2FloatMapView extends AbstractMap<Integer, Float> {

    private final Int2FloatMap map;
    private final BiFunction<Integer, Float, Float> put;
    private final Function<Integer, Float> remove;

    /**
     * Removes a key in one atomic step if it has the given value. Only concurrent maps set this.
     */
    private final BiPredicate<Integer, Float> removeEntry;

    public Int2FloatMapView(Int2FloatMap map) {
        this(map, null, null, null);
    }

    public Int2FloatMapView(Int2FloatMap map, BiFunction<Integer, Float, Float> put, Function<Integer, Float> remove) {
        this(map, put, remove, null);
    }

    public Int2FloatMapView(Int2FloatMap map, BiFunction<Integer, Float, Float> put, Function<Integer, Float> remove,
            BiPredicate<Integer, Float> removeEntry) {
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
        return key instanceof Integer k && map.containsKey(k);
    }

    @Override
    public boolean containsValue(Object value) {
        return value instanceof Float v && map.containsValue(v);
    }

    @Override
    public Float get(Object key) {
        if (key instanceof Integer k) {
            OptionalDouble value = map.getOptional(k);
            return value.isPresent() ? (float) value.getAsDouble() : null;
        }
        return null;
    }

    @Override
    public Float put(Integer key, Float value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        if (put != null) {
            return put.apply(key, value);
        }
        boolean present = map.containsKey(key);
        float old = map.put(key, value);
        return present ? old : null;
    }

    @Override
    public Float remove(Object key) {
        if (key instanceof Integer k) {
            if (remove != null) {
                return remove.apply(k);
            }
            boolean present = map.containsKey(k);
            float old = map.remove(k);
            return present ? old : null;
        }
        return null;
    }

    @Override
    public boolean remove(Object key, Object value) {
        if (removeEntry != null) {
            return key instanceof Integer k && value instanceof Float v && removeEntry.test(k, v);
        }
        return containsEntry(key, value) && remove(key) != null;
    }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public Set<Entry<Integer, Float>> entrySet() {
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
                return o instanceof Entry<?, ?> e && Int2FloatMapView.this.remove(e.getKey(), e.getValue());
            }

            @Override
            public void clear() {
                map.clear();
            }

            @Override
            public Iterator<Entry<Integer, Float>> iterator() {
                Int2FloatCursor cursor = map.cursor();
                return new Iterator<>() {

                    @Override
                    public boolean hasNext() {
                        return cursor.hasNext();
                    }

                    @Override
                    public Entry<Integer, Float> next() {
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
        return key instanceof Integer k && value instanceof Float v && map.containsKey(k) && map.get(k) == v;
    }

}
