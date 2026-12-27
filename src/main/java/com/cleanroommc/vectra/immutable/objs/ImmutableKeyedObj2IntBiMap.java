/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.bimap.ints.Int2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2IntBiMap;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.map.ints.Int2ObjMap;
import com.cleanroommc.vectra.api.map.objs.Obj2IntMap;
import com.cleanroommc.vectra.api.trait.CustomKeyed;
import com.cleanroommc.vectra.api.trait.IdentityKeyed;
import com.cleanroommc.vectra.map.ints.Int2ObjHashMap;

/**
 * Read-only bimap copy of an identity or custom strategy map. One map looks up keys, and a hash map looks up values.
 */
class ImmutableKeyedObj2IntBiMap<K> extends ImmutableKeyedObj2IntMap<K> implements Obj2IntBiMap<K> {

    private final Int2ObjMap<K> backward;

    ImmutableKeyedObj2IntBiMap(Obj2IntMap<K> delegate) {
        super(delegate);
        Int2ObjMap<K> values = new Int2ObjHashMap<>(delegate.size());
        delegate.forEach((key, value) -> {
            if (values.putIfAbsent(value, key) != null) {
                throw new IllegalArgumentException("Value already present: " + value);
            }
        });
        this.backward = values;
    }

    @Override
    public boolean containsValue(int value) {
        return backward.containsKey(value);
    }

    @Override
    public Int2ObjBiMap<K> inverse() {
        return new ImmutableInt2KeyedObjBiMap<>(backward, this);
    }

    @Override
    public int forcePut(K key, int value) {
        throw new UnsupportedOperationException();
    }

    static final class ByIdentity<K> extends ImmutableKeyedObj2IntBiMap<K> implements IdentityKeyed {

        ByIdentity(Obj2IntMap<K> delegate) {
            super(delegate);
        }

    }

    static final class ByStrategy<K> extends ImmutableKeyedObj2IntBiMap<K> implements CustomKeyed<K> {

        ByStrategy(Obj2IntMap<K> delegate) {
            super(delegate);
        }

        @Override
        @SuppressWarnings("unchecked")
        public HashStrategy<? super K> strategy() {
            return ((CustomKeyed<K>) delegate).strategy();
        }

    }

}
