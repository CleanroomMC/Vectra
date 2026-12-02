/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.objs;

import com.cleanroommc.vectra.api.map.objs.Obj2ObjCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;

import java.util.AbstractMap;
import java.util.Iterator;
import java.util.Set;
import java.util.function.BiPredicate;

@SuppressWarnings("unchecked")
public final class Obj2ObjMapView<K, V> extends AbstractMap<K, V> implements KeySemantics {

    private final Obj2ObjMap<K, V> map;

    /**
     * Removes a key in one atomic step if it has the given value instance. Only concurrent maps set this.
     */
    private final BiPredicate<K, V> removeEntry;

    public Obj2ObjMapView(Obj2ObjMap<K, V> map) {
        this(map, null);
    }

    public Obj2ObjMapView(Obj2ObjMap<K, V> map, BiPredicate<K, V> removeEntry) {
        this.map = map;
        this.removeEntry = removeEntry;
    }

    @Override
    public Object keySemantics() {
        return Contracts.keySemantics(map);
    }

    @Override
    public boolean equals(Object o) {
        return Contracts.compatibleKeys(this, o) && super.equals(o);
    }

    @Override
    public int hashCode() {
        return keySemantics() == null ? super.hashCode() : map.hashCode();
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public boolean containsKey(Object key) {
        return key != null && map.containsKey((K) key);
    }

    @Override
    public boolean containsValue(Object value) {
        return value != null && map.containsValue((V) value);
    }

    @Override
    public V get(Object key) {
        return key != null ? map.get((K) key) : null;
    }

    @Override
    public V put(K key, V value) {
        return map.put(key, value);
    }

    @Override
    public V remove(Object key) {
        return key != null ? map.remove((K) key) : null;
    }

    @Override
    public boolean remove(Object key, Object value) {
        if (removeEntry == null) {
            return containsEntry(key, value) && remove(key) != null;
        }

        // The map compares the value by identity, so a failure means another thread replaced it
        for (V v; value != null && value.equals(v = get(key));) {
            if (removeEntry.test((K) key, v)) {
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
    public Set<K> keySet() {
        return new KeySetView<>(this);
    }

    @Override
    public Set<Entry<K, V>> entrySet() {
        return new KeyedSetView<>() {

            @Override
            public Object keySemantics() {
                return Obj2ObjMapView.this.keySemantics();
            }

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
                return o instanceof Entry<?, ?> e && Obj2ObjMapView.this.remove(e.getKey(), e.getValue());
            }

            @Override
            public void clear() {
                map.clear();
            }

            @Override
            public Iterator<Entry<K, V>> iterator() {
                Obj2ObjCursor<K, V> cursor = map.cursor();
                return new Iterator<>() {

                    @Override
                    public boolean hasNext() {
                        return cursor.hasNext();
                    }

                    @Override
                    public Entry<K, V> next() {
                        cursor.next();
                        return Contracts.entry(keySemantics(), cursor.key(), cursor.value());
                    }

                    @Override
                    public void remove() {
                        cursor.remove();
                    }

                };
            }

            @Override
            Object keyOf(Object o) {
                return ((Entry<?, ?>) o).getKey();
            }

        };
    }

    private boolean containsEntry(Object key, Object value) {
        return key != null && value != null && value.equals(map.get((K) key));
    }

}
