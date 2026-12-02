/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.floats;

import com.cleanroommc.vectra.api.list.floats.FloatList;

import java.util.AbstractList;
import java.util.RandomAccess;

public final class FloatListView extends AbstractList<Float> implements RandomAccess {

    private final FloatList list;

    public FloatListView(FloatList list) {
        this.list = list;
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public Float get(int index) {
        return list.get(index);
    }

    @Override
    public Float set(int index, Float element) {
        return list.set(index, element);
    }

    @Override
    public void add(int index, Float element) {
        list.add(index, element);
    }

    @Override
    public Float remove(int index) {
        return list.removeAt(index);
    }

    @Override
    public boolean contains(Object o) {
        return o instanceof Float v && list.contains(v);
    }

    @Override
    public int indexOf(Object o) {
        return o instanceof Float v ? list.indexOf(v) : -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        return o instanceof Float v ? list.lastIndexOf(v) : -1;
    }

    @Override
    public void clear() {
        list.clear();
    }

}
