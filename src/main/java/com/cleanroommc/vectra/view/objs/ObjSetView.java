/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.objs;

import com.cleanroommc.vectra.api.set.objs.ObjSet;
import com.cleanroommc.vectra.internal.Contracts;

import java.util.Iterator;

@SuppressWarnings("unchecked")
public final class ObjSetView<E> extends KeyedSetView<E> {

    private final ObjSet<E> set;

    public ObjSetView(ObjSet<E> set) {
        this.set = set;
    }

    @Override
    public Object keySemantics() {
        return Contracts.keySemantics(set);
    }

    @Override
    public int size() {
        return set.size();
    }

    @Override
    public boolean contains(Object o) {
        return o != null && set.contains((E) o);
    }

    @Override
    public boolean add(E value) {
        return set.add(value);
    }

    @Override
    public boolean remove(Object o) {
        return o != null && set.remove((E) o);
    }

    @Override
    public void clear() {
        set.clear();
    }

    @Override
    public Iterator<E> iterator() {
        return set.iterator();
    }

}
