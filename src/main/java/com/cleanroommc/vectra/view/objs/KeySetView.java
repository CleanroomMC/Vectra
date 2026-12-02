/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.objs;

import com.cleanroommc.vectra.internal.Contracts;

import java.util.Iterator;
import java.util.Map;

/**
 * Key set of the map views in this package.
 */
final class KeySetView<K> extends KeyedSetView<K> {

    private final Map<K, ?> map;

    KeySetView(Map<K, ?> map) {
        this.map = map;
    }

    @Override
    public Object keySemantics() {
        return Contracts.keySemantics(map);
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public boolean contains(Object o) {
        return map.containsKey(o);
    }

    @Override
    public boolean remove(Object o) {
        return map.remove(o) != null;
    }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public Iterator<K> iterator() {
        Iterator<? extends Map.Entry<K, ?>> entries = map.entrySet().iterator();
        return new Iterator<>() {

            @Override
            public boolean hasNext() {
                return entries.hasNext();
            }

            @Override
            public K next() {
                return entries.next().getKey();
            }

            @Override
            public void remove() {
                entries.remove();
            }

        };
    }

}
