/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleFloatCharConsumer;
import com.cleanroommc.vectra.api.function.DoubleFloatToCharFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleFloat2CharTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleFloat2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleFloat2CharHashTable;

public final class ImmutableDoubleFloat2CharTable implements DoubleFloat2CharTable, Immutable {

    private static final DoubleFloat2CharTable EMPTY = new ImmutableDoubleFloat2CharTable(new DoubleFloat2CharHashTable());

    private final DoubleFloat2CharTable delegate;

    private ImmutableDoubleFloat2CharTable(DoubleFloat2CharTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleFloat2CharTable of() {
        return EMPTY;
    }

    public static DoubleFloat2CharTable copyOf(DoubleFloat2CharTable source) {
        if (source instanceof ImmutableDoubleFloat2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleFloat2CharHashTable copy = new DoubleFloat2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleFloat2CharTable(copy);
    }

    public static DoubleFloat2CharTable wrap(DoubleFloat2CharTable target) {
        if (target instanceof ImmutableDoubleFloat2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleFloat2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(double row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(double row, float column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(double row, float column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(double row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(double row, float column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(double row, float column, DoubleFloatToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleFloatCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleFloat2CharTableCursor cursor() {
        DoubleFloat2CharTableCursor cursor = delegate.cursor();
        return new DoubleFloat2CharTableCursor() {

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
