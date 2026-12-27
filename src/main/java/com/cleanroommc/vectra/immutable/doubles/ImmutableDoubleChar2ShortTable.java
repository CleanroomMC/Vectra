/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleCharShortConsumer;
import com.cleanroommc.vectra.api.function.DoubleCharToShortFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleChar2ShortTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleChar2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleChar2ShortHashTable;

public final class ImmutableDoubleChar2ShortTable implements DoubleChar2ShortTable, Immutable {

    private static final DoubleChar2ShortTable EMPTY = new ImmutableDoubleChar2ShortTable(new DoubleChar2ShortHashTable());

    private final DoubleChar2ShortTable delegate;

    private ImmutableDoubleChar2ShortTable(DoubleChar2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleChar2ShortTable of() {
        return EMPTY;
    }

    public static DoubleChar2ShortTable copyOf(DoubleChar2ShortTable source) {
        if (source instanceof ImmutableDoubleChar2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleChar2ShortHashTable copy = new DoubleChar2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleChar2ShortTable(copy);
    }

    public static DoubleChar2ShortTable wrap(DoubleChar2ShortTable target) {
        if (target instanceof ImmutableDoubleChar2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleChar2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(double row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(double row, char column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(double row, char column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(double row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(double row, char column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(double row, char column, DoubleCharToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleCharShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleChar2ShortTableCursor cursor() {
        DoubleChar2ShortTableCursor cursor = delegate.cursor();
        return new DoubleChar2ShortTableCursor() {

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
            public char column() {
                return cursor.column();
            }

            @Override
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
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
