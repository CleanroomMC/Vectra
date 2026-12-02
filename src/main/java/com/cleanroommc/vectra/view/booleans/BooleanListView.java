/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.booleans;

import com.cleanroommc.vectra.api.list.booleans.BooleanList;

import java.util.AbstractList;
import java.util.RandomAccess;

public final class BooleanListView extends AbstractList<Boolean> implements RandomAccess {

    private final BooleanList list;

    public BooleanListView(BooleanList list) {
        this.list = list;
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public Boolean get(int index) {
        return list.get(index);
    }

    @Override
    public Boolean set(int index, Boolean element) {
        return list.set(index, element);
    }

    @Override
    public void add(int index, Boolean element) {
        list.add(index, element);
    }

    @Override
    public Boolean remove(int index) {
        return list.removeAt(index);
    }

    @Override
    public boolean contains(Object o) {
        return o instanceof Boolean v && list.contains(v);
    }

    @Override
    public int indexOf(Object o) {
        return o instanceof Boolean v ? list.indexOf(v) : -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        return o instanceof Boolean v ? list.lastIndexOf(v) : -1;
    }

    @Override
    public void clear() {
        list.clear();
    }

}
