/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.chars;

import com.cleanroommc.vectra.api.collection.chars.CharIterator;
import com.cleanroommc.vectra.api.set.chars.CharSet;

import java.util.AbstractSet;
import java.util.Iterator;

public final class CharSetView extends AbstractSet<Character> {

    private final CharSet set;

    public CharSetView(CharSet set) {
        this.set = set;
    }

    @Override
    public int size() {
        return set.size();
    }

    @Override
    public boolean contains(Object o) {
        return o instanceof Character v && set.contains(v);
    }

    @Override
    public boolean add(Character value) {
        return set.add(value);
    }

    @Override
    public boolean remove(Object o) {
        return o instanceof Character v && set.removeValue(v);
    }

    @Override
    public void clear() {
        set.clear();
    }

    @Override
    public Iterator<Character> iterator() {
        CharIterator it = set.iterator();
        return new Iterator<>() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public Character next() {
                return it.nextChar();
            }

            @Override
            public void remove() {
                it.remove();
            }

        };
    }

}
