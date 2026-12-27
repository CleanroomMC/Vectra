/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.bimap.doubles.Double2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2DoubleBiMap;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.map.doubles.Double2ObjMap;
import com.cleanroommc.vectra.api.map.objs.Obj2DoubleMap;
import com.cleanroommc.vectra.api.trait.CustomKeyed;
import com.cleanroommc.vectra.api.trait.IdentityKeyed;
import com.cleanroommc.vectra.map.doubles.Double2ObjHashMap;

/**
 * Read-only bimap copy of an identity or custom strategy map. One map looks up keys, and a hash map looks up values.
 */
class ImmutableKeyedObj2DoubleBiMap<K> extends ImmutableKeyedObj2DoubleMap<K> implements Obj2DoubleBiMap<K> {

    private final Double2ObjMap<K> backward;

    ImmutableKeyedObj2DoubleBiMap(Obj2DoubleMap<K> delegate) {
        super(delegate);
        Double2ObjMap<K> values = new Double2ObjHashMap<>(delegate.size());
        delegate.forEach((key, value) -> {
            if (values.putIfAbsent(value, key) != null) {
                throw new IllegalArgumentException("Value already present: " + value);
            }
        });
        this.backward = values;
    }

    @Override
    public boolean containsValue(double value) {
        return backward.containsKey(value);
    }

    @Override
    public Double2ObjBiMap<K> inverse() {
        return new ImmutableDouble2KeyedObjBiMap<>(backward, this);
    }

    @Override
    public double forcePut(K key, double value) {
        throw new UnsupportedOperationException();
    }

    static final class ByIdentity<K> extends ImmutableKeyedObj2DoubleBiMap<K> implements IdentityKeyed {

        ByIdentity(Obj2DoubleMap<K> delegate) {
            super(delegate);
        }

    }

    static final class ByStrategy<K> extends ImmutableKeyedObj2DoubleBiMap<K> implements CustomKeyed<K> {

        ByStrategy(Obj2DoubleMap<K> delegate) {
            super(delegate);
        }

        @Override
        @SuppressWarnings("unchecked")
        public HashStrategy<? super K> strategy() {
            return ((CustomKeyed<K>) delegate).strategy();
        }

    }

}
