/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.objs;

import com.cleanroommc.vectra.api.map.objs.Obj2BooleanCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;

import java.util.AbstractMap;
import java.util.Iterator;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;

public final class Obj2BooleanMapView<K> extends AbstractMap<K, Boolean> implements KeySemantics {

    private final Obj2BooleanMap<K> map;
    private final BiFunction<K, Boolean, Boolean> put;
    private final Function<K, Boolean> remove;

    /**
     * Removes a key in one atomic step if it has the given value. Only concurrent maps set this.
     */
    private final BiPredicate<K, Boolean> removeEntry;

    public Obj2BooleanMapView(Obj2BooleanMap<K> map) {
        this(map, null, null, null);
    }

    public Obj2BooleanMapView(Obj2BooleanMap<K> map, BiFunction<K, Boolean, Boolean> put, Function<K, Boolean> remove) {
        this(map, put, remove, null);
    }

    public Obj2BooleanMapView(Obj2BooleanMap<K> map, BiFunction<K, Boolean, Boolean> put, Function<K, Boolean> remove,
            BiPredicate<K, Boolean> removeEntry) {
        this.map = map;
        this.put = put;
        this.remove = remove;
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
    @SuppressWarnings("unchecked")
    public boolean containsKey(Object key) {
        return key != null && map.containsKey((K) key);
    }

    @Override
    public boolean containsValue(Object value) {
        return value instanceof Boolean v && map.containsValue(v);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Boolean get(Object key) {
        if (key != null) {
            OptionalInt value = map.getOptional((K) key);
            return value.isPresent() ? (value.getAsInt() != 0) : null;
        }
        return null;
    }

    @Override
    public Boolean put(K key, Boolean value) {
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
    @SuppressWarnings("unchecked")
    public Boolean remove(Object key) {
        if (key != null) {
            if (remove != null) {
                return remove.apply((K) key);
            }
            boolean present = map.containsKey((K) key);
            boolean old = map.remove((K) key);
            return present ? old : null;
        }
        return null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean remove(Object key, Object value) {
        if (removeEntry != null) {
            return key != null && value instanceof Boolean v && removeEntry.test((K) key, v);
        }
        return containsEntry(key, value) && remove(key) != null;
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
    public Set<Entry<K, Boolean>> entrySet() {
        return new KeyedSetView<>() {

            @Override
            public Object keySemantics() {
                return Obj2BooleanMapView.this.keySemantics();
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
                return o instanceof Entry<?, ?> e && Obj2BooleanMapView.this.remove(e.getKey(), e.getValue());
            }

            @Override
            public void clear() {
                map.clear();
            }

            @Override
            public Iterator<Entry<K, Boolean>> iterator() {
                Obj2BooleanCursor<K> cursor = map.cursor();
                return new Iterator<>() {

                    @Override
                    public boolean hasNext() {
                        return cursor.hasNext();
                    }

                    @Override
                    public Entry<K, Boolean> next() {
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

    @SuppressWarnings("unchecked")
    private boolean containsEntry(Object key, Object value) {
        return key != null && value instanceof Boolean v && map.containsKey((K) key) && map.get((K) key) == v;
    }

}
