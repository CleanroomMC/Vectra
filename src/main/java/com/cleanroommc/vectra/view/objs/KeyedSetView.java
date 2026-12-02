/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.objs;

import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.map.objs.Obj2IntMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.map.objs.Obj2IntCustomHashMap;
import com.cleanroommc.vectra.map.refs.Ref2IntHashMap;

import java.util.AbstractSet;
import java.util.Collection;

/**
 * JDK set whose elements may compare by identity or a {@link HashStrategy}. The bulk operations match elements the way
 * this set does, since {@link AbstractSet} may leave the comparison to its argument.
 */
abstract class KeyedSetView<E> extends AbstractSet<E> implements KeySemantics {

    @Override
    public boolean equals(Object o) {
        return Contracts.compatibleKeys(this, o) && super.equals(o);
    }

    @Override
    public int hashCode() {
        Object semantics = keySemantics();
        if (semantics == null) {
            return super.hashCode();
        }
        int h = 0;
        for (E e : this) {
            // Entries already hash their key the way this set compares it
            h += keyOf(e) == e ? Contracts.keyHash(semantics, e) : e.hashCode();
        }
        return h;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;

        // The copy lets a view of the same map be the argument
        for (Object o : c.toArray()) {
            changed |= remove(o);
        }
        return changed;
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean retainAll(Collection<?> c) {
        Object semantics = keySemantics();
        if (semantics == null) {
            return super.retainAll(c);
        }
        Obj2IntMap<Object> kept = semantics == KeySemantics.Identity.class
                ? new Ref2IntHashMap<>()
                : new Obj2IntCustomHashMap<>((HashStrategy<Object>) semantics);
        for (Object o : c) {
            if (contains(o)) {
                kept.put(keyOf(o), 1);
            }
        }
        return removeIf(e -> !kept.containsKey(keyOf(e)));
    }

    /**
     * Returns the part of element {@code o} that {@link #keySemantics} compares.
     */
    Object keyOf(Object o) {
        return o;
    }

}
