/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjCharConsumer;
import com.cleanroommc.vectra.api.function.ObjCharPredicate;
import com.cleanroommc.vectra.api.map.objs.Obj2CharCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2CharMap;
import com.cleanroommc.vectra.api.map.objs.Obj2CharOrderedMap;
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
class ImmutableKeyedObj2CharOrderedMap<K> extends ImmutableKeyedObj2CharMap<K> implements Obj2CharOrderedMap<K> {

    private final Object[] order;

    ImmutableKeyedObj2CharOrderedMap(Obj2CharMap<K> delegate, Object[] order) {
        super(delegate);
        this.order = order;
    }

    @Override
    public Obj2CharOrderedMap<K> reversed() {
        Object[] reversed = new Object[order.length];
        for (int i = 0; i < order.length; i++) {
            reversed[i] = order[order.length - 1 - i];
        }
        return withOrder(reversed);
    }

    @Override
    public void forEach(ObjCharConsumer<? super K> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ObjCharPredicate<? super K> action) {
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
        return keyStream().mapToInt(delegate::get);
    }

    @Override
    public Obj2CharCursor<K> cursor() {
        return new Obj2CharCursor<>() {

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
            public char value() {
                return delegate.get(key());
            }

            @Override
            public void value(char value) {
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

    Obj2CharOrderedMap<K> withOrder(Object[] order) {
        return new ImmutableKeyedObj2CharOrderedMap<>(delegate, order);
    }

    static final class ByIdentity<K> extends ImmutableKeyedObj2CharOrderedMap<K> implements IdentityKeyed {

        ByIdentity(Obj2CharMap<K> delegate, Object[] order) {
            super(delegate, order);
        }

        @Override
        Obj2CharOrderedMap<K> withOrder(Object[] order) {
            return new ByIdentity<>(delegate, order);
        }

    }

    static final class ByStrategy<K> extends ImmutableKeyedObj2CharOrderedMap<K> implements CustomKeyed<K> {

        ByStrategy(Obj2CharMap<K> delegate, Object[] order) {
            super(delegate, order);
        }

        @Override
        @SuppressWarnings("unchecked")
        public HashStrategy<? super K> strategy() {
            return ((CustomKeyed<K>) delegate).strategy();
        }

        @Override
        Obj2CharOrderedMap<K> withOrder(Object[] order) {
            return new ByStrategy<>(delegate, order);
        }

    }

}
