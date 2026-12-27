/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.bimap.objs.Obj2ShortBiMap;
import com.cleanroommc.vectra.api.bimap.shorts.Short2ObjBiMap;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.map.objs.Obj2ShortMap;
import com.cleanroommc.vectra.api.map.shorts.Short2ObjMap;
import com.cleanroommc.vectra.api.trait.CustomKeyed;
import com.cleanroommc.vectra.api.trait.IdentityKeyed;
import com.cleanroommc.vectra.map.shorts.Short2ObjHashMap;

/**
 * Read-only bimap copy of an identity or custom strategy map. One map looks up keys, and a hash map looks up values.
 */
class ImmutableKeyedObj2ShortBiMap<K> extends ImmutableKeyedObj2ShortMap<K> implements Obj2ShortBiMap<K> {

    private final Short2ObjMap<K> backward;

    ImmutableKeyedObj2ShortBiMap(Obj2ShortMap<K> delegate) {
        super(delegate);
        Short2ObjMap<K> values = new Short2ObjHashMap<>(delegate.size());
        delegate.forEach((key, value) -> {
            if (values.putIfAbsent(value, key) != null) {
                throw new IllegalArgumentException("Value already present: " + value);
            }
        });
        this.backward = values;
    }

    @Override
    public boolean containsValue(short value) {
        return backward.containsKey(value);
    }

    @Override
    public Short2ObjBiMap<K> inverse() {
        return new ImmutableShort2KeyedObjBiMap<>(backward, this);
    }

    @Override
    public short forcePut(K key, short value) {
        throw new UnsupportedOperationException();
    }

    static final class ByIdentity<K> extends ImmutableKeyedObj2ShortBiMap<K> implements IdentityKeyed {

        ByIdentity(Obj2ShortMap<K> delegate) {
            super(delegate);
        }

    }

    static final class ByStrategy<K> extends ImmutableKeyedObj2ShortBiMap<K> implements CustomKeyed<K> {

        ByStrategy(Obj2ShortMap<K> delegate) {
            super(delegate);
        }

        @Override
        @SuppressWarnings("unchecked")
        public HashStrategy<? super K> strategy() {
            return ((CustomKeyed<K>) delegate).strategy();
        }

    }

}
