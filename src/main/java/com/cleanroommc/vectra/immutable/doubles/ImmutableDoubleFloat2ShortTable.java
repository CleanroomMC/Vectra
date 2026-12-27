/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleFloatShortConsumer;
import com.cleanroommc.vectra.api.function.DoubleFloatToShortFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleFloat2ShortTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleFloat2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleFloat2ShortHashTable;

public final class ImmutableDoubleFloat2ShortTable implements DoubleFloat2ShortTable, Immutable {

    private static final DoubleFloat2ShortTable EMPTY = new ImmutableDoubleFloat2ShortTable(new DoubleFloat2ShortHashTable());

    private final DoubleFloat2ShortTable delegate;

    private ImmutableDoubleFloat2ShortTable(DoubleFloat2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleFloat2ShortTable of() {
        return EMPTY;
    }

    public static DoubleFloat2ShortTable copyOf(DoubleFloat2ShortTable source) {
        if (source instanceof ImmutableDoubleFloat2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleFloat2ShortHashTable copy = new DoubleFloat2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleFloat2ShortTable(copy);
    }

    public static DoubleFloat2ShortTable wrap(DoubleFloat2ShortTable target) {
        if (target instanceof ImmutableDoubleFloat2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleFloat2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(double row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(double row, float column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(double row, float column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(double row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(double row, float column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(double row, float column, DoubleFloatToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleFloatShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleFloat2ShortTableCursor cursor() {
        DoubleFloat2ShortTableCursor cursor = delegate.cursor();
        return new DoubleFloat2ShortTableCursor() {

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
            public float column() {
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
