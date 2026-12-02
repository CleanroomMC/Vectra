/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.bytes;

import com.cleanroommc.vectra.api.list.bytes.ByteList;

import java.util.AbstractList;
import java.util.RandomAccess;

public final class ByteListView extends AbstractList<Byte> implements RandomAccess {

    private final ByteList list;

    public ByteListView(ByteList list) {
        this.list = list;
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public Byte get(int index) {
        return list.get(index);
    }

    @Override
    public Byte set(int index, Byte element) {
        return list.set(index, element);
    }

    @Override
    public void add(int index, Byte element) {
        list.add(index, element);
    }

    @Override
    public Byte remove(int index) {
        return list.removeAt(index);
    }

    @Override
    public boolean contains(Object o) {
        return o instanceof Byte v && list.contains(v);
    }

    @Override
    public int indexOf(Object o) {
        return o instanceof Byte v ? list.indexOf(v) : -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        return o instanceof Byte v ? list.lastIndexOf(v) : -1;
    }

    @Override
    public void clear() {
        list.clear();
    }

}
