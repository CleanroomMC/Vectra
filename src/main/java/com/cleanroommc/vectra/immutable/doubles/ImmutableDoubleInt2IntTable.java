/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleIntIntConsumer;
import com.cleanroommc.vectra.api.function.DoubleIntToIntFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleInt2IntTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleInt2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleInt2IntHashTable;

public final class ImmutableDoubleInt2IntTable implements DoubleInt2IntTable, Immutable {

    private static final DoubleInt2IntTable EMPTY = new ImmutableDoubleInt2IntTable(new DoubleInt2IntHashTable());

    private final DoubleInt2IntTable delegate;

    private ImmutableDoubleInt2IntTable(DoubleInt2IntTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleInt2IntTable of() {
        return EMPTY;
    }

    public static DoubleInt2IntTable copyOf(DoubleInt2IntTable source) {
        if (source instanceof ImmutableDoubleInt2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleInt2IntHashTable copy = new DoubleInt2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleInt2IntTable(copy);
    }

    public static DoubleInt2IntTable wrap(DoubleInt2IntTable target) {
        if (target instanceof ImmutableDoubleInt2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleInt2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(double row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(double row, int column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(double row, int column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(double row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(double row, int column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(double row, int column, DoubleIntToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleIntIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleInt2IntTableCursor cursor() {
        DoubleInt2IntTableCursor cursor = delegate.cursor();
        return new DoubleInt2IntTableCursor() {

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
            public int column() {
                return cursor.column();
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
