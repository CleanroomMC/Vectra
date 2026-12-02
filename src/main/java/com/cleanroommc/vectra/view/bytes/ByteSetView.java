/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.bytes;

import com.cleanroommc.vectra.api.collection.bytes.ByteIterator;
import com.cleanroommc.vectra.api.set.bytes.ByteSet;

import java.util.AbstractSet;
import java.util.Iterator;

public final class ByteSetView extends AbstractSet<Byte> {

    private final ByteSet set;

    public ByteSetView(ByteSet set) {
        this.set = set;
    }

    @Override
    public int size() {
        return set.size();
    }

    @Override
    public boolean contains(Object o) {
        return o instanceof Byte v && set.contains(v);
    }

    @Override
    public boolean add(Byte value) {
        return set.add(value);
    }

    @Override
    public boolean remove(Object o) {
        return o instanceof Byte v && set.removeValue(v);
    }

    @Override
    public void clear() {
        set.clear();
    }

    @Override
    public Iterator<Byte> iterator() {
        ByteIterator it = set.iterator();
        return new Iterator<>() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public Byte next() {
                return it.nextByte();
            }

            @Override
            public void remove() {
                it.remove();
            }

        };
    }

}
