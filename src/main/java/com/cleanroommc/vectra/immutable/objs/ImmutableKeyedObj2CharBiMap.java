/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.bimap.chars.Char2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2CharBiMap;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.map.chars.Char2ObjMap;
import com.cleanroommc.vectra.api.map.objs.Obj2CharMap;
import com.cleanroommc.vectra.api.trait.CustomKeyed;
import com.cleanroommc.vectra.api.trait.IdentityKeyed;
import com.cleanroommc.vectra.map.chars.Char2ObjHashMap;

/**
 * Read-only bimap copy of an identity or custom strategy map. One map looks up keys, and a hash map looks up values.
 */
class ImmutableKeyedObj2CharBiMap<K> extends ImmutableKeyedObj2CharMap<K> implements Obj2CharBiMap<K> {

    private final Char2ObjMap<K> backward;

    ImmutableKeyedObj2CharBiMap(Obj2CharMap<K> delegate) {
        super(delegate);
        Char2ObjMap<K> values = new Char2ObjHashMap<>(delegate.size());
        delegate.forEach((key, value) -> {
            if (values.putIfAbsent(value, key) != null) {
                throw new IllegalArgumentException("Value already present: " + value);
            }
        });
        this.backward = values;
    }

    @Override
    public boolean containsValue(char value) {
        return backward.containsKey(value);
    }

    @Override
    public Char2ObjBiMap<K> inverse() {
        return new ImmutableChar2KeyedObjBiMap<>(backward, this);
    }

    @Override
    public char forcePut(K key, char value) {
        throw new UnsupportedOperationException();
    }

    static final class ByIdentity<K> extends ImmutableKeyedObj2CharBiMap<K> implements IdentityKeyed {

        ByIdentity(Obj2CharMap<K> delegate) {
            super(delegate);
        }

    }

    static final class ByStrategy<K> extends ImmutableKeyedObj2CharBiMap<K> implements CustomKeyed<K> {

        ByStrategy(Obj2CharMap<K> delegate) {
            super(delegate);
        }

        @Override
        @SuppressWarnings("unchecked")
        public HashStrategy<? super K> strategy() {
            return ((CustomKeyed<K>) delegate).strategy();
        }

    }

}
