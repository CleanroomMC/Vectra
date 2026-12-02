/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.doubles;

import com.cleanroommc.vectra.api.list.doubles.DoubleList;

import java.util.AbstractList;
import java.util.RandomAccess;

public final class DoubleListView extends AbstractList<Double> implements RandomAccess {

    private final DoubleList list;

    public DoubleListView(DoubleList list) {
        this.list = list;
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public Double get(int index) {
        return list.get(index);
    }

    @Override
    public Double set(int index, Double element) {
        return list.set(index, element);
    }

    @Override
    public void add(int index, Double element) {
        list.add(index, element);
    }

    @Override
    public Double remove(int index) {
        return list.removeAt(index);
    }

    @Override
    public boolean contains(Object o) {
        return o instanceof Double v && list.contains(v);
    }

    @Override
    public int indexOf(Object o) {
        return o instanceof Double v ? list.indexOf(v) : -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        return o instanceof Double v ? list.lastIndexOf(v) : -1;
    }

    @Override
    public void clear() {
        list.clear();
    }

}
