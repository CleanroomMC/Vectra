/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.bytes;

import com.cleanroommc.vectra.api.map.bytes.Byte2ObjCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2ObjMap;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiPredicate;

public final class Byte2ObjMapView<V> extends AbstractMap<Byte, V> {

    private final Byte2ObjMap<V> map;

    /**
     * Removes a key in one atomic step if it has the given value instance. Only concurrent maps set this.
     */
    private final BiPredicate<Byte, V> removeEntry;

    public Byte2ObjMapView(Byte2ObjMap<V> map) {
        this(map, null);
    }

    public Byte2ObjMapView(Byte2ObjMap<V> map, BiPredicate<Byte, V> removeEntry) {
        this.map = map;
        this.removeEntry = removeEntry;
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public boolean containsKey(Object key) {
        return key instanceof Byte k && map.containsKey(k);
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean containsValue(Object value) {
        return value != null && map.containsValue((V) value);
    }

    @Override
    public V get(Object key) {
        return key instanceof Byte k ? map.get(k) : null;
    }

    @Override
    public V put(Byte key, V value) {
        return map.put(Objects.requireNonNull(key), value);
    }

    @Override
    public V remove(Object key) {
        return key instanceof Byte k ? map.remove(k) : null;
    }

    @Override
    public boolean remove(Object key, Object value) {
        if (removeEntry == null) {
            return containsEntry(key, value) && remove(key) != null;
        }

        // The map compares the value by identity, so a failure means another thread replaced it
        for (V v; value != null && value.equals(v = get(key));) {
            if (removeEntry.test((Byte) key, v)) {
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
    public Set<Entry<Byte, V>> entrySet() {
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
                return o instanceof Entry<?, ?> e && Byte2ObjMapView.this.remove(e.getKey(), e.getValue());
            }

            @Override
            public void clear() {
                map.clear();
            }

            @Override
            public Iterator<Entry<Byte, V>> iterator() {
                Byte2ObjCursor<V> cursor = map.cursor();
                return new Iterator<>() {

                    @Override
                    public boolean hasNext() {
                        return cursor.hasNext();
                    }

                    @Override
                    public Entry<Byte, V> next() {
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
        return key instanceof Byte k && value != null && value.equals(map.get(k));
    }

}
