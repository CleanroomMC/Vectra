/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleCharLongConsumer;
import com.cleanroommc.vectra.api.function.DoubleCharToLongFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleChar2LongTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleChar2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleChar2LongHashTable;

public final class ImmutableDoubleChar2LongTable implements DoubleChar2LongTable, Immutable {

    private static final DoubleChar2LongTable EMPTY = new ImmutableDoubleChar2LongTable(new DoubleChar2LongHashTable());

    private final DoubleChar2LongTable delegate;

    private ImmutableDoubleChar2LongTable(DoubleChar2LongTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleChar2LongTable of() {
        return EMPTY;
    }

    public static DoubleChar2LongTable copyOf(DoubleChar2LongTable source) {
        if (source instanceof ImmutableDoubleChar2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleChar2LongHashTable copy = new DoubleChar2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleChar2LongTable(copy);
    }

    public static DoubleChar2LongTable wrap(DoubleChar2LongTable target) {
        if (target instanceof ImmutableDoubleChar2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleChar2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(double row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(double row, char column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(double row, char column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(double row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(double row, char column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(double row, char column, DoubleCharToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleCharLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleChar2LongTableCursor cursor() {
        DoubleChar2LongTableCursor cursor = delegate.cursor();
        return new DoubleChar2LongTableCursor() {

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
