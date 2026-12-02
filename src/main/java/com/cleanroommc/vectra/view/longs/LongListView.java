/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.longs;

import com.cleanroommc.vectra.api.list.longs.LongList;

import java.util.AbstractList;
import java.util.RandomAccess;

public final class LongListView extends AbstractList<Long> implements RandomAccess {

    private final LongList list;

    public LongListView(LongList list) {
        this.list = list;
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public Long get(int index) {
        return list.get(index);
    }

    @Override
    public Long set(int index, Long element) {
        return list.set(index, element);
    }

    @Override
    public void add(int index, Long element) {
        list.add(index, element);
    }

    @Override
    public Long remove(int index) {
        return list.removeAt(index);
    }

    @Override
    public boolean contains(Object o) {
        return o instanceof Long v && list.contains(v);
    }

    @Override
    public int indexOf(Object o) {
        return o instanceof Long v ? list.indexOf(v) : -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        return o instanceof Long v ? list.lastIndexOf(v) : -1;
    }

    @Override
    public void clear() {
        list.clear();
    }

}
