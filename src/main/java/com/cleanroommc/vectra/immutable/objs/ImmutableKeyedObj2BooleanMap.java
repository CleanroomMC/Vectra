/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjBooleanConsumer;
import com.cleanroommc.vectra.api.function.ObjBooleanPredicate;
import com.cleanroommc.vectra.api.function.ObjBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.ToBooleanFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanMap;
import com.cleanroommc.vectra.api.trait.CustomKeyed;
import com.cleanroommc.vectra.api.trait.IdentityKeyed;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.view.objs.Obj2BooleanMapView;

import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Read-only copy that keeps the source's kind of map behind it, so keys compare and iterate as they did in the
 * source.
 */
class ImmutableKeyedObj2BooleanMap<K> implements Obj2BooleanMap<K>, Immutable, KeySemantics {

    final Obj2BooleanMap<K> delegate;

    ImmutableKeyedObj2BooleanMap(Obj2BooleanMap<K> delegate) {
        this.delegate = delegate;
    }

    @Override
    public Object keySemantics() {
        return Contracts.keySemantics(delegate);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(K key) {
        return delegate.get(key);
    }

    @Override
    public boolean getOrDefault(K key, boolean fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(K key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(K key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(boolean value) {
        return delegate.containsValue(value);
    }

    @Override
    public boolean put(K key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean putIfAbsent(K key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2BooleanMap<? extends K> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean updateAndGet(K key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndUpdate(K key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean accumulateAndGet(K key, boolean x, BooleanBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndAccumulate(K key, boolean x, BooleanBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(K key, ToBooleanFunction<? super K> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfPresent(K key, ObjBooleanToBooleanFunction<? super K> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean merge(K key, boolean value, BooleanBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjBooleanConsumer<? super K> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjBooleanPredicate<? super K> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjBooleanPredicate<? super K> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Stream<K> keyStream() {
        return delegate.keyStream();
    }

    @Override
    public IntStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Obj2BooleanCursor<K> cursor() {
        Obj2BooleanCursor<K> cursor = delegate.cursor();
        return new Obj2BooleanCursor<>() {

            @Override
            public boolean hasNext() {
                return cursor.hasNext();
            }

            @Override
            public void next() {
                cursor.next();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

            @Override
            public K key() {
                return cursor.key();
            }

            @Override
            public boolean value() {
                return cursor.value();
            }

            @Override
            public void value(boolean value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<K, Boolean> asMap() {
        return new Obj2BooleanMapView<>(this);
    }

    @Override
    public boolean equals(Object o) {
        return Contracts.equals(this, o);
    }

    @Override
    public int hashCode() {
        return delegate.hashCode();
    }

    @Override
    public String toString() {
        return delegate.toString();
    }

    static final class ByIdentity<K> extends ImmutableKeyedObj2BooleanMap<K> implements IdentityKeyed {

        ByIdentity(Obj2BooleanMap<K> delegate) {
            super(delegate);
        }

    }

    static final class ByStrategy<K> extends ImmutableKeyedObj2BooleanMap<K> implements CustomKeyed<K> {

        ByStrategy(Obj2BooleanMap<K> delegate) {
            super(delegate);
        }

        @Override
        @SuppressWarnings("unchecked")
        public HashStrategy<? super K> strategy() {
            return ((CustomKeyed<K>) delegate).strategy();
        }

    }

}
