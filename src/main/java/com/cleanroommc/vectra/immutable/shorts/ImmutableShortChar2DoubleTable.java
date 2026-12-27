/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortCharDoubleConsumer;
import com.cleanroommc.vectra.api.function.ShortCharToDoubleFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortChar2DoubleTable;
import com.cleanroommc.vectra.api.table.shorts.ShortChar2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortChar2DoubleHashTable;

public final class ImmutableShortChar2DoubleTable implements ShortChar2DoubleTable, Immutable {

    private static final ShortChar2DoubleTable EMPTY = new ImmutableShortChar2DoubleTable(new ShortChar2DoubleHashTable());

    private final ShortChar2DoubleTable delegate;

    private ImmutableShortChar2DoubleTable(ShortChar2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static ShortChar2DoubleTable of() {
        return EMPTY;
    }

    public static ShortChar2DoubleTable copyOf(ShortChar2DoubleTable source) {
        if (source instanceof ImmutableShortChar2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortChar2DoubleHashTable copy = new ShortChar2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortChar2DoubleTable(copy);
    }

    public static ShortChar2DoubleTable wrap(ShortChar2DoubleTable target) {
        if (target instanceof ImmutableShortChar2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortChar2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(short row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(short row, char column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(short row, char column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(short row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(short row, char column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(short row, char column, ShortCharToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortCharDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortChar2DoubleTableCursor cursor() {
        ShortChar2DoubleTableCursor cursor = delegate.cursor();
        return new ShortChar2DoubleTableCursor() {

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
            public short row() {
                return cursor.row();
            }

            @Override
            public char column() {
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
