/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.shorts;

import com.cleanroommc.vectra.api.list.shorts.ShortList;

import java.util.AbstractList;
import java.util.RandomAccess;

public final class ShortListView extends AbstractList<Short> implements RandomAccess {

    private final ShortList list;

    public ShortListView(ShortList list) {
        this.list = list;
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public Short get(int index) {
        return list.get(index);
    }

    @Override
    public Short set(int index, Short element) {
        return list.set(index, element);
    }

    @Override
    public void add(int index, Short element) {
        list.add(index, element);
    }

    @Override
    public Short remove(int index) {
        return list.removeAt(index);
    }

    @Override
    public boolean contains(Object o) {
        return o instanceof Short v && list.contains(v);
    }

    @Override
    public int indexOf(Object o) {
        return o instanceof Short v ? list.indexOf(v) : -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        return o instanceof Short v ? list.lastIndexOf(v) : -1;
    }

    @Override
    public void clear() {
        list.clear();
    }

}
