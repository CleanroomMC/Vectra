/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleShortLongConsumer;
import com.cleanroommc.vectra.api.function.DoubleShortToLongFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleShort2LongTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleShort2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleShort2LongHashTable;

public final class ImmutableDoubleShort2LongTable implements DoubleShort2LongTable, Immutable {

    private static final DoubleShort2LongTable EMPTY = new ImmutableDoubleShort2LongTable(new DoubleShort2LongHashTable());

    private final DoubleShort2LongTable delegate;

    private ImmutableDoubleShort2LongTable(DoubleShort2LongTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleShort2LongTable of() {
        return EMPTY;
    }

    public static DoubleShort2LongTable copyOf(DoubleShort2LongTable source) {
        if (source instanceof ImmutableDoubleShort2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleShort2LongHashTable copy = new DoubleShort2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleShort2LongTable(copy);
    }

    public static DoubleShort2LongTable wrap(DoubleShort2LongTable target) {
        if (target instanceof ImmutableDoubleShort2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleShort2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(double row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(double row, short column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(double row, short column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(double row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(double row, short column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(double row, short column, DoubleShortToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleShortLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleShort2LongTableCursor cursor() {
        DoubleShort2LongTableCursor cursor = delegate.cursor();
        return new DoubleShort2LongTableCursor() {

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
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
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
