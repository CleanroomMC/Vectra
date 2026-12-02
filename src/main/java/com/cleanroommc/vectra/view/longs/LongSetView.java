/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.longs;

import com.cleanroommc.vectra.api.collection.longs.LongIterator;
import com.cleanroommc.vectra.api.set.longs.LongSet;

import java.util.AbstractSet;
import java.util.Iterator;

public final class LongSetView extends AbstractSet<Long> {

    private final LongSet set;

    public LongSetView(LongSet set) {
        this.set = set;
    }

    @Override
    public int size() {
        return set.size();
    }

    @Override
    public boolean contains(Object o) {
        return o instanceof Long v && set.contains(v);
    }

    @Override
    public boolean add(Long value) {
        return set.add(value);
    }

    @Override
    public boolean remove(Object o) {
        return o instanceof Long v && set.removeValue(v);
    }

    @Override
    public void clear() {
        set.clear();
    }

    @Override
    public Iterator<Long> iterator() {
        LongIterator it = set.iterator();
        return new Iterator<>() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public Long next() {
                return it.nextLong();
            }

            @Override
            public void remove() {
                it.remove();
            }

        };
    }

}
