/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.shorts;

import com.cleanroommc.vectra.api.map.shorts.Short2LongCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2LongMap;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalLong;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;

public final class Short2LongMapView extends AbstractMap<Short, Long> {

    private final Short2LongMap map;
    private final BiFunction<Short, Long, Long> put;
    private final Function<Short, Long> remove;

    /**
     * Removes a key in one atomic step if it has the given value. Only concurrent maps set this.
     */
    private final BiPredicate<Short, Long> removeEntry;

    public Short2LongMapView(Short2LongMap map) {
        this(map, null, null, null);
    }

    public Short2LongMapView(Short2LongMap map, BiFunction<Short, Long, Long> put, Function<Short, Long> remove) {
        this(map, put, remove, null);
    }

    public Short2LongMapView(Short2LongMap map, BiFunction<Short, Long, Long> put, Function<Short, Long> remove,
            BiPredicate<Short, Long> removeEntry) {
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
        return value instanceof Long v && map.containsValue(v);
    }

    @Override
    public Long get(Object key) {
        if (key instanceof Short k) {
            OptionalLong value = map.getOptional(k);
            return value.isPresent() ? value.getAsLong() : null;
        }
        return null;
    }

    @Override
    public Long put(Short key, Long value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        if (put != null) {
            return put.apply(key, value);
        }
        boolean present = map.containsKey(key);
        long old = map.put(key, value);
        return present ? old : null;
    }

    @Override
    public Long remove(Object key) {
        if (key instanceof Short k) {
            if (remove != null) {
                return remove.apply(k);
            }
            boolean present = map.containsKey(k);
            long old = map.remove(k);
            return present ? old : null;
        }
        return null;
    }

    @Override
    public boolean remove(Object key, Object value) {
        if (removeEntry != null) {
            return key instanceof Short k && value instanceof Long v && removeEntry.test(k, v);
        }
        return containsEntry(key, value) && remove(key) != null;
    }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public Set<Entry<Short, Long>> entrySet() {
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
                return o instanceof Entry<?, ?> e && Short2LongMapView.this.remove(e.getKey(), e.getValue());
            }

            @Override
            public void clear() {
                map.clear();
            }

            @Override
            public Iterator<Entry<Short, Long>> iterator() {
                Short2LongCursor cursor = map.cursor();
                return new Iterator<>() {

                    @Override
                    public boolean hasNext() {
                        return cursor.hasNext();
                    }

                    @Override
                    public Entry<Short, Long> next() {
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
        return key instanceof Short k && value instanceof Long v && map.getOrDefault(k, ~v) == v;
    }

}
