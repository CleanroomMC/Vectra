/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleDoubleCharConsumer;
import com.cleanroommc.vectra.api.function.DoubleDoubleToCharFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleDouble2CharTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleDouble2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleDouble2CharHashTable;

public final class ImmutableDoubleDouble2CharTable implements DoubleDouble2CharTable, Immutable {

    private static final DoubleDouble2CharTable EMPTY = new ImmutableDoubleDouble2CharTable(new DoubleDouble2CharHashTable());

    private final DoubleDouble2CharTable delegate;

    private ImmutableDoubleDouble2CharTable(DoubleDouble2CharTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleDouble2CharTable of() {
        return EMPTY;
    }

    public static DoubleDouble2CharTable copyOf(DoubleDouble2CharTable source) {
        if (source instanceof ImmutableDoubleDouble2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleDouble2CharHashTable copy = new DoubleDouble2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleDouble2CharTable(copy);
    }

    public static DoubleDouble2CharTable wrap(DoubleDouble2CharTable target) {
        if (target instanceof ImmutableDoubleDouble2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleDouble2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(double row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(double row, double column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(double row, double column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(double row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(double row, double column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(double row, double column, DoubleDoubleToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleDoubleCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleDouble2CharTableCursor cursor() {
        DoubleDouble2CharTableCursor cursor = delegate.cursor();
        return new DoubleDouble2CharTableCursor() {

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
            public double column() {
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
