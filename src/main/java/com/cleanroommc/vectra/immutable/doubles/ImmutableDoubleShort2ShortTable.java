/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleShortShortConsumer;
import com.cleanroommc.vectra.api.function.DoubleShortToShortFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleShort2ShortTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleShort2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleShort2ShortHashTable;

public final class ImmutableDoubleShort2ShortTable implements DoubleShort2ShortTable, Immutable {

    private static final DoubleShort2ShortTable EMPTY = new ImmutableDoubleShort2ShortTable(new DoubleShort2ShortHashTable());

    private final DoubleShort2ShortTable delegate;

    private ImmutableDoubleShort2ShortTable(DoubleShort2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleShort2ShortTable of() {
        return EMPTY;
    }

    public static DoubleShort2ShortTable copyOf(DoubleShort2ShortTable source) {
        if (source instanceof ImmutableDoubleShort2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleShort2ShortHashTable copy = new DoubleShort2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleShort2ShortTable(copy);
    }

    public static DoubleShort2ShortTable wrap(DoubleShort2ShortTable target) {
        if (target instanceof ImmutableDoubleShort2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleShort2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(double row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(double row, short column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(double row, short column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(double row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(double row, short column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(double row, short column, DoubleShortToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleShortShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleShort2ShortTableCursor cursor() {
        DoubleShort2ShortTableCursor cursor = delegate.cursor();
        return new DoubleShort2ShortTableCursor() {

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
            public short column() {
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
