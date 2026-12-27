/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleCharCharConsumer;
import com.cleanroommc.vectra.api.function.DoubleCharToCharFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleChar2CharTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleChar2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleChar2CharHashTable;

public final class ImmutableDoubleChar2CharTable implements DoubleChar2CharTable, Immutable {

    private static final DoubleChar2CharTable EMPTY = new ImmutableDoubleChar2CharTable(new DoubleChar2CharHashTable());

    private final DoubleChar2CharTable delegate;

    private ImmutableDoubleChar2CharTable(DoubleChar2CharTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleChar2CharTable of() {
        return EMPTY;
    }

    public static DoubleChar2CharTable copyOf(DoubleChar2CharTable source) {
        if (source instanceof ImmutableDoubleChar2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleChar2CharHashTable copy = new DoubleChar2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleChar2CharTable(copy);
    }

    public static DoubleChar2CharTable wrap(DoubleChar2CharTable target) {
        if (target instanceof ImmutableDoubleChar2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleChar2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(double row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(double row, char column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(double row, char column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(double row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(double row, char column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(double row, char column, DoubleCharToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleCharCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleChar2CharTableCursor cursor() {
        DoubleChar2CharTableCursor cursor = delegate.cursor();
        return new DoubleChar2CharTableCursor() {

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
