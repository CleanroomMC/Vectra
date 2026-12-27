/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjOrderedMap;
import com.cleanroommc.vectra.api.trait.CustomKeyed;
import com.cleanroommc.vectra.api.trait.IdentityKeyed;
import com.cleanroommc.vectra.internal.Contracts;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.stream.Stream;

/**
 * Read-only ordered copy of an identity or custom strategy map. A hash map finds the values, and an array holds the
 * keys in encounter order.
 */
class ImmutableKeyedObj2ObjOrderedMap<K, V> extends ImmutableKeyedObj2ObjMap<K, V> implements Obj2ObjOrderedMap<K, V> {

    private final Object[] order;

    ImmutableKeyedObj2ObjOrderedMap(Obj2ObjMap<K, V> delegate, Object[] order) {
        super(delegate);
        this.order = order;
    }

    @Override
    public Obj2ObjOrderedMap<K, V> reversed() {
        Object[] reversed = new Object[order.length];
        for (int i = 0; i < order.length; i++) {
            reversed[i] = order[order.length - 1 - i];
        }
        return withOrder(reversed);
    }

    @Override
    public void forEach(BiConsumer<? super K, ? super V> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(BiPredicate<? super K, ? super V> action) {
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
    public Stream<V> valueStream() {
        return keyStream().map(delegate::get);
    }

    @Override
    public Obj2ObjCursor<K, V> cursor() {
        return new Obj2ObjCursor<>() {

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
            public V value() {
                return delegate.get(key());
            }

            @Override
            public void value(V value) {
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

    Obj2ObjOrderedMap<K, V> withOrder(Object[] order) {
        return new ImmutableKeyedObj2ObjOrderedMap<>(delegate, order);
    }

    static final class ByIdentity<K, V> extends ImmutableKeyedObj2ObjOrderedMap<K, V> implements IdentityKeyed {

        ByIdentity(Obj2ObjMap<K, V> delegate, Object[] order) {
            super(delegate, order);
        }

        @Override
        Obj2ObjOrderedMap<K, V> withOrder(Object[] order) {
            return new ByIdentity<>(delegate, order);
        }

    }

    static final class ByStrategy<K, V> extends ImmutableKeyedObj2ObjOrderedMap<K, V> implements CustomKeyed<K> {

        ByStrategy(Obj2ObjMap<K, V> delegate, Object[] order) {
            super(delegate, order);
        }

        @Override
        @SuppressWarnings("unchecked")
        public HashStrategy<? super K> strategy() {
            return ((CustomKeyed<K>) delegate).strategy();
        }

        @Override
        Obj2ObjOrderedMap<K, V> withOrder(Object[] order) {
            return new ByStrategy<>(delegate, order);
        }

    }

}
