/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.doubles;

import com.cleanroommc.vectra.api.map.doubles.Double2ObjCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2ObjMap;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiPredicate;

public final class Double2ObjMapView<V> extends AbstractMap<Double, V> {

    private final Double2ObjMap<V> map;

    /**
     * Removes a key in one atomic step if it has the given value instance. Only concurrent maps set this.
     */
    private final BiPredicate<Double, V> removeEntry;

    public Double2ObjMapView(Double2ObjMap<V> map) {
        this(map, null);
    }

    public Double2ObjMapView(Double2ObjMap<V> map, BiPredicate<Double, V> removeEntry) {
        this.map = map;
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
    @SuppressWarnings("unchecked")
    public boolean containsValue(Object value) {
        return value != null && map.containsValue((V) value);
    }

    @Override
    public V get(Object key) {
        return key instanceof Double k ? map.get(k) : null;
    }

    @Override
    public V put(Double key, V value) {
        return map.put(Objects.requireNonNull(key), value);
    }

    @Override
    public V remove(Object key) {
        return key instanceof Double k ? map.remove(k) : null;
    }

    @Override
    public boolean remove(Object key, Object value) {
        if (removeEntry == null) {
            return containsEntry(key, value) && remove(key) != null;
        }

        // The map compares the value by identity, so a failure means another thread replaced it
        for (V v; value != null && value.equals(v = get(key));) {
            if (removeEntry.test((Double) key, v)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public Set<Entry<Double, V>> entrySet() {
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
                return o instanceof Entry<?, ?> e && Double2ObjMapView.this.remove(e.getKey(), e.getValue());
            }

            @Override
            public void clear() {
                map.clear();
            }

            @Override
            public Iterator<Entry<Double, V>> iterator() {
                Double2ObjCursor<V> cursor = map.cursor();
                return new Iterator<>() {

                    @Override
                    public boolean hasNext() {
                        return cursor.hasNext();
                    }

                    @Override
                    public Entry<Double, V> next() {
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
        return key instanceof Double k && value != null && value.equals(map.get(k));
    }

}
