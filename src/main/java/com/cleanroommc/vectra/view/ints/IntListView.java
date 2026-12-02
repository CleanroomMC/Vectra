/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.ints;

import com.cleanroommc.vectra.api.list.ints.IntList;

import java.util.AbstractList;
import java.util.RandomAccess;

public final class IntListView extends AbstractList<Integer> implements RandomAccess {

    private final IntList list;

    public IntListView(IntList list) {
        this.list = list;
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public Integer get(int index) {
        return list.get(index);
    }

    @Override
    public Integer set(int index, Integer element) {
        return list.set(index, element);
    }

    @Override
    public void add(int index, Integer element) {
        list.add(index, element);
    }

    @Override
    public Integer remove(int index) {
        return list.removeAt(index);
    }

    @Override
    public boolean contains(Object o) {
        return o instanceof Integer v && list.contains(v);
    }

    @Override
    public int indexOf(Object o) {
        return o instanceof Integer v ? list.indexOf(v) : -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        return o instanceof Integer v ? list.lastIndexOf(v) : -1;
    }

    @Override
    public void clear() {
        list.clear();
    }

}
