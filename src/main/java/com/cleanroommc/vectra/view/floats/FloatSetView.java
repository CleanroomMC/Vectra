/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.floats;

import com.cleanroommc.vectra.api.collection.floats.FloatIterator;
import com.cleanroommc.vectra.api.set.floats.FloatSet;

import java.util.AbstractSet;
import java.util.Iterator;

public final class FloatSetView extends AbstractSet<Float> {

    private final FloatSet set;

    public FloatSetView(FloatSet set) {
        this.set = set;
    }

    @Override
    public int size() {
        return set.size();
    }

    @Override
    public boolean contains(Object o) {
        return o instanceof Float v && set.contains(v);
    }

    @Override
    public boolean add(Float value) {
        return set.add(value);
    }

    @Override
    public boolean remove(Object o) {
        return o instanceof Float v && set.removeValue(v);
    }

    @Override
    public void clear() {
        set.clear();
    }

    @Override
    public Iterator<Float> iterator() {
        FloatIterator it = set.iterator();
        return new Iterator<>() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public Float next() {
                return it.nextFloat();
            }

            @Override
            public void remove() {
                it.remove();
            }

        };
    }

}
