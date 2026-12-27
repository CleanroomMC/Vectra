/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleDoubleIntConsumer;
import com.cleanroommc.vectra.api.function.DoubleDoubleToIntFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleDouble2IntTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleDouble2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleDouble2IntHashTable;

public final class ImmutableDoubleDouble2IntTable implements DoubleDouble2IntTable, Immutable {

    private static final DoubleDouble2IntTable EMPTY = new ImmutableDoubleDouble2IntTable(new DoubleDouble2IntHashTable());

    private final DoubleDouble2IntTable delegate;

    private ImmutableDoubleDouble2IntTable(DoubleDouble2IntTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleDouble2IntTable of() {
        return EMPTY;
    }

    public static DoubleDouble2IntTable copyOf(DoubleDouble2IntTable source) {
        if (source instanceof ImmutableDoubleDouble2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleDouble2IntHashTable copy = new DoubleDouble2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleDouble2IntTable(copy);
    }

    public static DoubleDouble2IntTable wrap(DoubleDouble2IntTable target) {
        if (target instanceof ImmutableDoubleDouble2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleDouble2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(double row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(double row, double column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(double row, double column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(double row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(double row, double column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(double row, double column, DoubleDoubleToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleDoubleIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleDouble2IntTableCursor cursor() {
        DoubleDouble2IntTableCursor cursor = delegate.cursor();
        return new DoubleDouble2IntTableCursor() {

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
