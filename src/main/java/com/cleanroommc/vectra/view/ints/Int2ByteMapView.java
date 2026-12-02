/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.ints;

import com.cleanroommc.vectra.api.map.ints.Int2ByteCursor;
import com.cleanroommc.vectra.api.map.ints.Int2ByteMap;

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

public final class Int2ByteMapView extends AbstractMap<Integer, Byte> {

    private final Int2ByteMap map;
    private final BiFunction<Integer, Byte, Byte> put;
    private final Function<Integer, Byte> remove;

    /**
     * Removes a key in one atomic step if it has the given value. Only concurrent maps set this.
     */
    private final BiPredicate<Integer, Byte> removeEntry;

    public Int2ByteMapView(Int2ByteMap map) {
        this(map, null, null, null);
    }

    public Int2ByteMapView(Int2ByteMap map, BiFunction<Integer, Byte, Byte> put, Function<Integer, Byte> remove) {
        this(map, put, remove, null);
    }

    public Int2ByteMapView(Int2ByteMap map, BiFunction<Integer, Byte, Byte> put, Function<Integer, Byte> remove,
            BiPredicate<Integer, Byte> removeEntry) {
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
        return value instanceof Byte v && map.containsValue(v);
    }

    @Override
    public Byte get(Object key) {
        if (key instanceof Integer k) {
            OptionalInt value = map.getOptional(k);
            return value.isPresent() ? (byte) value.getAsInt() : null;
        }
        return null;
    }

    @Override
    public Byte put(Integer key, Byte value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        if (put != null) {
            return put.apply(key, value);
        }
        boolean present = map.containsKey(key);
        byte old = map.put(key, value);
        return present ? old : null;
    }

    @Override
    public Byte remove(Object key) {
        if (key instanceof Integer k) {
            if (remove != null) {
                return remove.apply(k);
            }
            boolean present = map.containsKey(k);
            byte old = map.remove(k);
            return present ? old : null;
        }
        return null;
    }

    @Override
    public boolean remove(Object key, Object value) {
        if (removeEntry != null) {
            return key instanceof Integer k && value instanceof Byte v && removeEntry.test(k, v);
        }
        return containsEntry(key, value) && remove(key) != null;
    }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public Set<Entry<Integer, Byte>> entrySet() {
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
                return o instanceof Entry<?, ?> e && Int2ByteMapView.this.remove(e.getKey(), e.getValue());
            }

            @Override
            public void clear() {
                map.clear();
            }

            @Override
            public Iterator<Entry<Integer, Byte>> iterator() {
                Int2ByteCursor cursor = map.cursor();
                return new Iterator<>() {

                    @Override
                    public boolean hasNext() {
                        return cursor.hasNext();
                    }

                    @Override
                    public Entry<Integer, Byte> next() {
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
        return key instanceof Integer k && value instanceof Byte v && map.getOrDefault(k, (byte) (~v)) == v;
    }

}
