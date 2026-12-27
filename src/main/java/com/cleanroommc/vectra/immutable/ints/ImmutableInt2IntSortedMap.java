/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntComparator;
import com.cleanroommc.vectra.api.function.IntIntConsumer;
import com.cleanroommc.vectra.api.function.IntIntPredicate;
import com.cleanroommc.vectra.api.map.ints.Int2IntCursor;
import com.cleanroommc.vectra.api.map.ints.Int2IntMap;
import com.cleanroommc.vectra.api.map.ints.Int2IntSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.ints.Int2IntTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

public final class ImmutableInt2IntSortedMap implements Int2IntSortedMap, Immutable {

    private final Int2IntSortedMap delegate;

    private ImmutableInt2IntSortedMap(Int2IntSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Int2IntSortedMap of() {
        return new ImmutableInt2IntSortedMap(new Int2IntTreeMap());
    }

    public static Int2IntSortedMap copyOf(Int2IntMap source) {
        if (source instanceof ImmutableInt2IntSortedMap immutable) {
            return immutable;
        }
        Int2IntTreeMap copy = new Int2IntTreeMap(source instanceof Int2IntSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableInt2IntSortedMap(copy);
    }

    public static Int2IntSortedMap wrap(Int2IntSortedMap target) {
        if (target instanceof ImmutableInt2IntSortedMap) {
            return target;
        }
        return new ImmutableInt2IntSortedMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(int key) {
        return delegate.get(key);
    }

    @Override
    public int getOrDefault(int key, int fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(int key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(int key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(int value) {
        return delegate.containsValue(value);
    }

    @Override
    public int put(int key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int putIfAbsent(int key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Int2IntMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(int key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAdd(int key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int updateAndGet(int key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndUpdate(int key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int incrementAndGet(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndIncrement(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int decrementAndGet(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndDecrement(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int accumulateAndGet(int key, int x, IntBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAccumulate(int key, int x, IntBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(int key, IntUnaryOperator mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfPresent(int key, IntBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int merge(int key, int value, IntBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntIntPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntIntPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
        return delegate.keyStream();
    }

    @Override
    public IntStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Int2IntCursor cursor() {
        Int2IntCursor cursor = delegate.cursor();
        return new Int2IntCursor() {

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
            public int key() {
                return cursor.key();
            }

            @Override
            public int value() {
                return cursor.value();
            }

            @Override
            public void value(int value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Integer, Integer> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public int firstKey() {
        return delegate.firstKey();
    }

    @Override
    public int lastKey() {
        return delegate.lastKey();
    }

    @Override
    public int floorKey(int key, int fallback) {
        return delegate.floorKey(key, fallback);
    }

    @Override
    public int ceilingKey(int key, int fallback) {
        return delegate.ceilingKey(key, fallback);
    }

    @Override
    public int lowerKey(int key, int fallback) {
        return delegate.lowerKey(key, fallback);
    }

    @Override
    public int higherKey(int key, int fallback) {
        return delegate.higherKey(key, fallback);
    }

    @Override
    public IntComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public Int2IntSortedMap reversed() {
        return new ImmutableInt2IntSortedMap(delegate.reversed());
    }

    @Override
    public boolean equals(Object o) {
        return o == this || delegate.equals(o);
    }

    @Override
    public int hashCode() {
        return delegate.hashCode();
    }

    @Override
    public String toString() {
        return delegate.toString();
    }

}
