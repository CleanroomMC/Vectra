/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleShortCharConsumer;
import com.cleanroommc.vectra.api.function.DoubleShortToCharFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleShort2CharTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleShort2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleShort2CharHashTable;

public final class ImmutableDoubleShort2CharTable implements DoubleShort2CharTable, Immutable {

    private static final DoubleShort2CharTable EMPTY = new ImmutableDoubleShort2CharTable(new DoubleShort2CharHashTable());

    private final DoubleShort2CharTable delegate;

    private ImmutableDoubleShort2CharTable(DoubleShort2CharTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleShort2CharTable of() {
        return EMPTY;
    }

    public static DoubleShort2CharTable copyOf(DoubleShort2CharTable source) {
        if (source instanceof ImmutableDoubleShort2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleShort2CharHashTable copy = new DoubleShort2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleShort2CharTable(copy);
    }

    public static DoubleShort2CharTable wrap(DoubleShort2CharTable target) {
        if (target instanceof ImmutableDoubleShort2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleShort2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(double row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(double row, short column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(double row, short column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(double row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(double row, short column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(double row, short column, DoubleShortToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleShortCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleShort2CharTableCursor cursor() {
        DoubleShort2CharTableCursor cursor = delegate.cursor();
        return new DoubleShort2CharTableCursor() {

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
