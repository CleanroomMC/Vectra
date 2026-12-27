/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleShortIntConsumer;
import com.cleanroommc.vectra.api.function.DoubleShortToIntFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleShort2IntTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleShort2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleShort2IntHashTable;

public final class ImmutableDoubleShort2IntTable implements DoubleShort2IntTable, Immutable {

    private static final DoubleShort2IntTable EMPTY = new ImmutableDoubleShort2IntTable(new DoubleShort2IntHashTable());

    private final DoubleShort2IntTable delegate;

    private ImmutableDoubleShort2IntTable(DoubleShort2IntTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleShort2IntTable of() {
        return EMPTY;
    }

    public static DoubleShort2IntTable copyOf(DoubleShort2IntTable source) {
        if (source instanceof ImmutableDoubleShort2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleShort2IntHashTable copy = new DoubleShort2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleShort2IntTable(copy);
    }

    public static DoubleShort2IntTable wrap(DoubleShort2IntTable target) {
        if (target instanceof ImmutableDoubleShort2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleShort2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(double row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(double row, short column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(double row, short column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(double row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(double row, short column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(double row, short column, DoubleShortToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleShortIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleShort2IntTableCursor cursor() {
        DoubleShort2IntTableCursor cursor = delegate.cursor();
        return new DoubleShort2IntTableCursor() {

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
