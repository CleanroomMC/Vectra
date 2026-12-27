/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjBooleanConsumer;
import com.cleanroommc.vectra.api.function.ObjBooleanPredicate;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanMap;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanOrderedMap;
import com.cleanroommc.vectra.api.trait.CustomKeyed;
import com.cleanroommc.vectra.api.trait.IdentityKeyed;
import com.cleanroommc.vectra.internal.Contracts;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Read-only ordered copy of an identity or custom strategy map. A hash map finds the values, and an array holds the
 * keys in encounter order.
 */
class ImmutableKeyedObj2BooleanOrderedMap<K> extends ImmutableKeyedObj2BooleanMap<K>
        implements Obj2BooleanOrderedMap<K> {

    private final Object[] order;

    ImmutableKeyedObj2BooleanOrderedMap(Obj2BooleanMap<K> delegate, Object[] order) {
        super(delegate);
        this.order = order;
    }

    @Override
    public Obj2BooleanOrderedMap<K> reversed() {
        Object[] reversed = new Object[order.length];
        for (int i = 0; i < order.length; i++) {
            reversed[i] = order[order.length - 1 - i];
        }
        return withOrder(reversed);
    }

    @Override
    public void forEach(ObjBooleanConsumer<? super K> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ObjBooleanPredicate<? super K> action) {
        for (Object key : order) {
            if (!action.test((K) key, delegate.get((K) key))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Stream<K> keyStream() {
        return Arrays.stream(order).map(key -> (K) key);
    }

    @Override
    public IntStream valueStream() {
        return keyStream().mapToInt(key -> delegate.get(key) ? 1 : 0);
    }

    @Override
    public Obj2BooleanCursor<K> cursor() {
        return new Obj2BooleanCursor<>() {

            private int index = -1;

            @Override
            public boolean hasNext() {
                return index + 1 < order.length;
            }

            @Override
            public void next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                index++;
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

            @Override
            public K key() {
                if (index < 0) {
                    throw new IllegalStateException();
                }
                return (K) order[index];
            }

            @Override
            public boolean value() {
                return delegate.get(key());
            }

            @Override
            public void value(boolean value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public K firstKey() {
        if (order.length == 0) {
            throw new NoSuchElementException();
        }
        return (K) order[0];
    }

    @Override
    public K lastKey() {
        if (order.length == 0) {
            throw new NoSuchElementException();
        }
        return (K) order[order.length - 1];
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    Obj2BooleanOrderedMap<K> withOrder(Object[] order) {
        return new ImmutableKeyedObj2BooleanOrderedMap<>(delegate, order);
    }

    static final class ByIdentity<K> extends ImmutableKeyedObj2BooleanOrderedMap<K> implements IdentityKeyed {

        ByIdentity(Obj2BooleanMap<K> delegate, Object[] order) {
            super(delegate, order);
        }

        @Override
        Obj2BooleanOrderedMap<K> withOrder(Object[] order) {
            return new ByIdentity<>(delegate, order);
        }

    }

    static final class ByStrategy<K> extends ImmutableKeyedObj2BooleanOrderedMap<K> implements CustomKeyed<K> {

        ByStrategy(Obj2BooleanMap<K> delegate, Object[] order) {
            super(delegate, order);
        }

        @Override
        @SuppressWarnings("unchecked")
        public HashStrategy<? super K> strategy() {
            return ((CustomKeyed<K>) delegate).strategy();
        }

        @Override
        Obj2BooleanOrderedMap<K> withOrder(Object[] order) {
            return new ByStrategy<>(delegate, order);
        }

    }

}
