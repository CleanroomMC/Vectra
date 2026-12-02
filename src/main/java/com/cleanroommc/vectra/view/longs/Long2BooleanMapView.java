/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.longs;

import com.cleanroommc.vectra.api.map.longs.Long2BooleanCursor;
import com.cleanroommc.vectra.api.map.longs.Long2BooleanMap;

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

public final class Long2BooleanMapView extends AbstractMap<Long, Boolean> {

    private final Long2BooleanMap map;
    private final BiFunction<Long, Boolean, Boolean> put;
    private final Function<Long, Boolean> remove;

    /**
     * Removes a key in one atomic step if it has the given value. Only concurrent maps set this.
     */
    private final BiPredicate<Long, Boolean> removeEntry;

    public Long2BooleanMapView(Long2BooleanMap map) {
        this(map, null, null, null);
    }

    public Long2BooleanMapView(Long2BooleanMap map, BiFunction<Long, Boolean, Boolean> put,
            Function<Long, Boolean> remove) {
        this(map, put, remove, null);
    }

    public Long2BooleanMapView(Long2BooleanMap map, BiFunction<Long, Boolean, Boolean> put,
            Function<Long, Boolean> remove, BiPredicate<Long, Boolean> removeEntry) {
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
        return key instanceof Long k && map.containsKey(k);
    }

    @Override
    public boolean containsValue(Object value) {
        return value instanceof Boolean v && map.containsValue(v);
    }

    @Override
    public Boolean get(Object key) {
        if (key instanceof Long k) {
            OptionalInt value = map.getOptional(k);
            return value.isPresent() ? (value.getAsInt() != 0) : null;
        }
        return null;
    }

    @Override
    public Boolean put(Long key, Boolean value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        if (put != null) {
            return put.apply(key, value);
        }
        boolean present = map.containsKey(key);
        boolean old = map.put(key, value);
        return present ? old : null;
    }

    @Override
    public Boolean remove(Object key) {
        if (key instanceof Long k) {
            if (remove != null) {
                return remove.apply(k);
            }
            boolean present = map.containsKey(k);
            boolean old = map.remove(k);
            return present ? old : null;
        }
        return null;
    }

    @Override
    public boolean remove(Object key, Object value) {
        if (removeEntry != null) {
            return key instanceof Long k && value instanceof Boolean v && removeEntry.test(k, v);
        }
        return containsEntry(key, value) && remove(key) != null;
    }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public Set<Entry<Long, Boolean>> entrySet() {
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
                return o instanceof Entry<?, ?> e && Long2BooleanMapView.this.remove(e.getKey(), e.getValue());
            }

            @Override
            public void clear() {
                map.clear();
            }

            @Override
            public Iterator<Entry<Long, Boolean>> iterator() {
                Long2BooleanCursor cursor = map.cursor();
                return new Iterator<>() {

                    @Override
                    public boolean hasNext() {
                        return cursor.hasNext();
                    }

                    @Override
                    public Entry<Long, Boolean> next() {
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
        return key instanceof Long k && value instanceof Boolean v && map.containsKey(k) && map.get(k) == v;
    }

}
