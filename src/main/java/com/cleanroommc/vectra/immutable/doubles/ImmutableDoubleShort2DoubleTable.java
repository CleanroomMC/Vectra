/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleShortDoubleConsumer;
import com.cleanroommc.vectra.api.function.DoubleShortToDoubleFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleShort2DoubleTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleShort2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleShort2DoubleHashTable;

public final class ImmutableDoubleShort2DoubleTable implements DoubleShort2DoubleTable, Immutable {

    private static final DoubleShort2DoubleTable EMPTY = new ImmutableDoubleShort2DoubleTable(new DoubleShort2DoubleHashTable());

    private final DoubleShort2DoubleTable delegate;

    private ImmutableDoubleShort2DoubleTable(DoubleShort2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleShort2DoubleTable of() {
        return EMPTY;
    }

    public static DoubleShort2DoubleTable copyOf(DoubleShort2DoubleTable source) {
        if (source instanceof ImmutableDoubleShort2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleShort2DoubleHashTable copy = new DoubleShort2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleShort2DoubleTable(copy);
    }

    public static DoubleShort2DoubleTable wrap(DoubleShort2DoubleTable target) {
        if (target instanceof ImmutableDoubleShort2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleShort2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(double row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(double row, short column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(double row, short column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(double row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(double row, short column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(double row, short column, DoubleShortToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleShortDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleShort2DoubleTableCursor cursor() {
        DoubleShort2DoubleTableCursor cursor = delegate.cursor();
        return new DoubleShort2DoubleTableCursor() {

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
            public double value() {
                return cursor.value();
            }

            @Override
            public void value(double value) {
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
