/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.objs;

import com.cleanroommc.vectra.api.list.objs.ObjList;

import java.util.AbstractList;
import java.util.RandomAccess;

@SuppressWarnings("unchecked")
public final class ObjListView<E> extends AbstractList<E> implements RandomAccess {

    private final ObjList<E> list;

    public ObjListView(ObjList<E> list) {
        this.list = list;
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public E get(int index) {
        return list.get(index);
    }

    @Override
    public E set(int index, E element) {
        return list.set(index, element);
    }

    @Override
    public void add(int index, E element) {
        list.add(index, element);
    }

    @Override
    public E remove(int index) {
        return list.removeAt(index);
    }

    @Override
    public boolean contains(Object o) {
        return o != null && list.contains((E) o);
    }

    @Override
    public int indexOf(Object o) {
        return o == null ? -1 : list.indexOf((E) o);
    }

    @Override
    public int lastIndexOf(Object o) {
        return o == null ? -1 : list.lastIndexOf((E) o);
    }

    @Override
    public void clear() {
        list.clear();
    }

}
