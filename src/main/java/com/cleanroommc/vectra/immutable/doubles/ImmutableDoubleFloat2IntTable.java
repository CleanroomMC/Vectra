/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleFloatIntConsumer;
import com.cleanroommc.vectra.api.function.DoubleFloatToIntFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleFloat2IntTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleFloat2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleFloat2IntHashTable;

public final class ImmutableDoubleFloat2IntTable implements DoubleFloat2IntTable, Immutable {

    private static final DoubleFloat2IntTable EMPTY = new ImmutableDoubleFloat2IntTable(new DoubleFloat2IntHashTable());

    private final DoubleFloat2IntTable delegate;

    private ImmutableDoubleFloat2IntTable(DoubleFloat2IntTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleFloat2IntTable of() {
        return EMPTY;
    }

    public static DoubleFloat2IntTable copyOf(DoubleFloat2IntTable source) {
        if (source instanceof ImmutableDoubleFloat2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleFloat2IntHashTable copy = new DoubleFloat2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleFloat2IntTable(copy);
    }

    public static DoubleFloat2IntTable wrap(DoubleFloat2IntTable target) {
        if (target instanceof ImmutableDoubleFloat2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleFloat2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(double row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(double row, float column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(double row, float column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(double row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(double row, float column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(double row, float column, DoubleFloatToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleFloatIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleFloat2IntTableCursor cursor() {
        DoubleFloat2IntTableCursor cursor = delegate.cursor();
        return new DoubleFloat2IntTableCursor() {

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
