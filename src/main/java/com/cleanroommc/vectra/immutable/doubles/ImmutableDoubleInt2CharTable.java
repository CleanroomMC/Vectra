/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleIntCharConsumer;
import com.cleanroommc.vectra.api.function.DoubleIntToCharFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleInt2CharTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleInt2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleInt2CharHashTable;

public final class ImmutableDoubleInt2CharTable implements DoubleInt2CharTable, Immutable {

    private static final DoubleInt2CharTable EMPTY = new ImmutableDoubleInt2CharTable(new DoubleInt2CharHashTable());

    private final DoubleInt2CharTable delegate;

    private ImmutableDoubleInt2CharTable(DoubleInt2CharTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleInt2CharTable of() {
        return EMPTY;
    }

    public static DoubleInt2CharTable copyOf(DoubleInt2CharTable source) {
        if (source instanceof ImmutableDoubleInt2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleInt2CharHashTable copy = new DoubleInt2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleInt2CharTable(copy);
    }

    public static DoubleInt2CharTable wrap(DoubleInt2CharTable target) {
        if (target instanceof ImmutableDoubleInt2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleInt2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(double row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(double row, int column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(double row, int column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(double row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(double row, int column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(double row, int column, DoubleIntToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleIntCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleInt2CharTableCursor cursor() {
        DoubleInt2CharTableCursor cursor = delegate.cursor();
        return new DoubleInt2CharTableCursor() {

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
