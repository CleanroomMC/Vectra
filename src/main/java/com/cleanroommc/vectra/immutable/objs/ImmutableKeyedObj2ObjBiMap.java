/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.bimap.objs.Obj2ObjBiMap;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.api.trait.CustomKeyed;
import com.cleanroommc.vectra.api.trait.IdentityKeyed;
import com.cleanroommc.vectra.map.objs.Obj2ObjHashMap;

/**
 * Read-only bimap copy of an identity or custom strategy map. One map looks up keys, and a hash map looks up values.
 */
class ImmutableKeyedObj2ObjBiMap<K, V> extends ImmutableKeyedObj2ObjMap<K, V> implements Obj2ObjBiMap<K, V> {

    private final Obj2ObjMap<V, K> backward;

    ImmutableKeyedObj2ObjBiMap(Obj2ObjMap<K, V> delegate) {
        super(delegate);
        Obj2ObjMap<V, K> values = new Obj2ObjHashMap<>(delegate.size());
        delegate.forEach((key, value) -> {
            if (values.putIfAbsent(value, key) != null) {
                throw new IllegalArgumentException("Value already present: " + value);
            }
        });
        this.backward = values;
    }

    @Override
    public boolean containsValue(V value) {
        return backward.containsKey(value);
    }

    @Override
    public Obj2ObjBiMap<V, K> inverse() {
        return new ImmutableObj2KeyedObjBiMap<>(backward, this);
    }

    @Override
    public V forcePut(K key, V value) {
        throw new UnsupportedOperationException();
    }

    static final class ByIdentity<K, V> extends ImmutableKeyedObj2ObjBiMap<K, V> implements IdentityKeyed {

        ByIdentity(Obj2ObjMap<K, V> delegate) {
            super(delegate);
        }

    }

    static final class ByStrategy<K, V> extends ImmutableKeyedObj2ObjBiMap<K, V> implements CustomKeyed<K> {

        ByStrategy(Obj2ObjMap<K, V> delegate) {
            super(delegate);
        }

        @Override
        @SuppressWarnings("unchecked")
        public HashStrategy<? super K> strategy() {
            return ((CustomKeyed<K>) delegate).strategy();
        }

    }

}
