/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.chars;

import com.cleanroommc.vectra.api.list.chars.CharList;

import java.util.AbstractList;
import java.util.RandomAccess;

public final class CharListView extends AbstractList<Character> implements RandomAccess {

    private final CharList list;

    public CharListView(CharList list) {
        this.list = list;
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public Character get(int index) {
        return list.get(index);
    }

    @Override
    public Character set(int index, Character element) {
        return list.set(index, element);
    }

    @Override
    public void add(int index, Character element) {
        list.add(index, element);
    }

    @Override
    public Character remove(int index) {
        return list.removeAt(index);
    }

    @Override
    public boolean contains(Object o) {
        return o instanceof Character v && list.contains(v);
    }

    @Override
    public int indexOf(Object o) {
        return o instanceof Character v ? list.indexOf(v) : -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        return o instanceof Character v ? list.lastIndexOf(v) : -1;
    }

    @Override
    public void clear() {
        list.clear();
    }

}
