/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.doubles;

import com.cleanroommc.vectra.api.collection.doubles.DoubleIterator;
import com.cleanroommc.vectra.api.set.doubles.DoubleSet;

import java.util.AbstractSet;
import java.util.Iterator;

public final class DoubleSetView extends AbstractSet<Double> {

    private final DoubleSet set;

    public DoubleSetView(DoubleSet set) {
        this.set = set;
    }

    @Override
    public int size() {
        return set.size();
    }

    @Override
    public boolean contains(Object o) {
        return o instanceof Double v && set.contains(v);
    }

    @Override
    public boolean add(Double value) {
        return set.add(value);
    }

    @Override
    public boolean remove(Object o) {
        return o instanceof Double v && set.removeValue(v);
    }

    @Override
    public void clear() {
        set.clear();
    }

    @Override
    public Iterator<Double> iterator() {
        DoubleIterator it = set.iterator();
        return new Iterator<>() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public Double next() {
                return it.nextDouble();
            }

            @Override
            public void remove() {
                it.remove();
            }

        };
    }

}
