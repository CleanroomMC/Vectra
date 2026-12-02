/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.ints;

import com.cleanroommc.vectra.api.collection.ints.IntIterator;
import com.cleanroommc.vectra.api.set.ints.IntSet;

import java.util.AbstractSet;
import java.util.Iterator;

public final class IntSetView extends AbstractSet<Integer> {

    private final IntSet set;

    public IntSetView(IntSet set) {
        this.set = set;
    }

    @Override
    public int size() {
        return set.size();
    }

    @Override
    public boolean contains(Object o) {
        return o instanceof Integer v && set.contains(v);
    }

    @Override
    public boolean add(Integer value) {
        return set.add(value);
    }

    @Override
    public boolean remove(Object o) {
        return o instanceof Integer v && set.removeValue(v);
    }

    @Override
    public void clear() {
        set.clear();
    }

    @Override
    public Iterator<Integer> iterator() {
        IntIterator it = set.iterator();
        return new Iterator<>() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public Integer next() {
                return it.nextInt();
            }

            @Override
            public void remove() {
                it.remove();
            }

        };
    }

}
