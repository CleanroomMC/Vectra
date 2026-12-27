/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleObjCharConsumer;
import com.cleanroommc.vectra.api.function.DoubleObjToCharFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleObj2CharTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleObj2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleObj2CharHashTable;

public final class ImmutableDoubleObj2CharTable<C> implements DoubleObj2CharTable<C>, Immutable {

    private static final DoubleObj2CharTable<?> EMPTY = new ImmutableDoubleObj2CharTable<>(new DoubleObj2CharHashTable<>());

    private final DoubleObj2CharTable<C> delegate;

    private ImmutableDoubleObj2CharTable(DoubleObj2CharTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> DoubleObj2CharTable<C> of() {
        return (DoubleObj2CharTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> DoubleObj2CharTable<C> copyOf(DoubleObj2CharTable<C> source) {
        if (source instanceof ImmutableDoubleObj2CharTable<?> immutable) {
            return (DoubleObj2CharTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleObj2CharHashTable<C> copy = new DoubleObj2CharHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleObj2CharTable<>(copy);
    }

    public static <C> DoubleObj2CharTable<C> wrap(DoubleObj2CharTable<C> target) {
        if (target instanceof ImmutableDoubleObj2CharTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleObj2CharTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(double row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(double row, C column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(double row, C column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(double row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(double row, C column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(double row, C column, DoubleObjToCharFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleObjCharConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleObj2CharTableCursor<C> cursor() {
        DoubleObj2CharTableCursor<C> cursor = delegate.cursor();
        return new DoubleObj2CharTableCursor<>() {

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
            public double row() {
                return cursor.row();
            }

            @Override
            public C column() {
                return cursor.column();
            }

            @Override
            public char value() {
                return cursor.value();
            }

            @Override
            public void value(char value) {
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
