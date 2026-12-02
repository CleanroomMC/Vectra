/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.shorts;

import com.cleanroommc.vectra.api.collection.shorts.ShortIterator;
import com.cleanroommc.vectra.api.set.shorts.ShortSet;

import java.util.AbstractSet;
import java.util.Iterator;

public final class ShortSetView extends AbstractSet<Short> {

    private final ShortSet set;

    public ShortSetView(ShortSet set) {
        this.set = set;
    }

    @Override
    public int size() {
        return set.size();
    }

    @Override
    public boolean contains(Object o) {
        return o instanceof Short v && set.contains(v);
    }

    @Override
    public boolean add(Short value) {
        return set.add(value);
    }

    @Override
    public boolean remove(Object o) {
        return o instanceof Short v && set.removeValue(v);
    }

    @Override
    public void clear() {
        set.clear();
    }

    @Override
    public Iterator<Short> iterator() {
        ShortIterator it = set.iterator();
        return new Iterator<>() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public Short next() {
                return it.nextShort();
            }

            @Override
            public void remove() {
                it.remove();
            }

        };
    }

}
