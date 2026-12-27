/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.bimap.bytes.Byte2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2ByteBiMap;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.map.bytes.Byte2ObjMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ByteMap;
import com.cleanroommc.vectra.api.trait.CustomKeyed;
import com.cleanroommc.vectra.api.trait.IdentityKeyed;
import com.cleanroommc.vectra.map.bytes.Byte2ObjHashMap;

/**
 * Read-only bimap copy of an identity or custom strategy map. One map looks up keys, and a hash map looks up values.
 */
class ImmutableKeyedObj2ByteBiMap<K> extends ImmutableKeyedObj2ByteMap<K> implements Obj2ByteBiMap<K> {

    private final Byte2ObjMap<K> backward;

    ImmutableKeyedObj2ByteBiMap(Obj2ByteMap<K> delegate) {
        super(delegate);
        Byte2ObjMap<K> values = new Byte2ObjHashMap<>(delegate.size());
        delegate.forEach((key, value) -> {
            if (values.putIfAbsent(value, key) != null) {
                throw new IllegalArgumentException("Value already present: " + value);
            }
        });
        this.backward = values;
    }

    @Override
    public boolean containsValue(byte value) {
        return backward.containsKey(value);
    }

    @Override
    public Byte2ObjBiMap<K> inverse() {
        return new ImmutableByte2KeyedObjBiMap<>(backward, this);
    }

    @Override
    public byte forcePut(K key, byte value) {
        throw new UnsupportedOperationException();
    }

    static final class ByIdentity<K> extends ImmutableKeyedObj2ByteBiMap<K> implements IdentityKeyed {

        ByIdentity(Obj2ByteMap<K> delegate) {
            super(delegate);
        }

    }

    static final class ByStrategy<K> extends ImmutableKeyedObj2ByteBiMap<K> implements CustomKeyed<K> {

        ByStrategy(Obj2ByteMap<K> delegate) {
            super(delegate);
        }

        @Override
        @SuppressWarnings("unchecked")
        public HashStrategy<? super K> strategy() {
            return ((CustomKeyed<K>) delegate).strategy();
        }

    }

}
