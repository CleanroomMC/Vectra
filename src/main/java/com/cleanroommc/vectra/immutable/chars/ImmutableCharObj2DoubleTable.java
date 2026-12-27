/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharObjDoubleConsumer;
import com.cleanroommc.vectra.api.function.CharObjToDoubleFunction;
import com.cleanroommc.vectra.api.table.chars.CharObj2DoubleTable;
import com.cleanroommc.vectra.api.table.chars.CharObj2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharObj2DoubleHashTable;

public final class ImmutableCharObj2DoubleTable<C> implements CharObj2DoubleTable<C>, Immutable {

    private static final CharObj2DoubleTable<?> EMPTY = new ImmutableCharObj2DoubleTable<>(new CharObj2DoubleHashTable<>());

    private final CharObj2DoubleTable<C> delegate;

    private ImmutableCharObj2DoubleTable(CharObj2DoubleTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> CharObj2DoubleTable<C> of() {
        return (CharObj2DoubleTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> CharObj2DoubleTable<C> copyOf(CharObj2DoubleTable<C> source) {
        if (source instanceof ImmutableCharObj2DoubleTable<?> immutable) {
            return (CharObj2DoubleTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharObj2DoubleHashTable<C> copy = new CharObj2DoubleHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableCharObj2DoubleTable<>(copy);
    }

    public static <C> CharObj2DoubleTable<C> wrap(CharObj2DoubleTable<C> target) {
        if (target instanceof ImmutableCharObj2DoubleTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharObj2DoubleTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(char row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(char row, C column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(char row, C column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(char row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(char row, C column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(char row, C column, CharObjToDoubleFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharObjDoubleConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public CharObj2DoubleTableCursor<C> cursor() {
        CharObj2DoubleTableCursor<C> cursor = delegate.cursor();
        return new CharObj2DoubleTableCursor<>() {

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
            public char row() {
                return cursor.row();
            }

            @Override
            public C column() {
                return cursor.column();
            }

            @Override
            public double value() {
                return cursor.value();
            }

            @Override
            public void value(double value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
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
