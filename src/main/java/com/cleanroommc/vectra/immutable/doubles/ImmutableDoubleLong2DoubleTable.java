/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleLongDoubleConsumer;
import com.cleanroommc.vectra.api.function.DoubleLongToDoubleFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleLong2DoubleTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleLong2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleLong2DoubleHashTable;

public final class ImmutableDoubleLong2DoubleTable implements DoubleLong2DoubleTable, Immutable {

    private static final DoubleLong2DoubleTable EMPTY = new ImmutableDoubleLong2DoubleTable(new DoubleLong2DoubleHashTable());

    private final DoubleLong2DoubleTable delegate;

    private ImmutableDoubleLong2DoubleTable(DoubleLong2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleLong2DoubleTable of() {
        return EMPTY;
    }

    public static DoubleLong2DoubleTable copyOf(DoubleLong2DoubleTable source) {
        if (source instanceof ImmutableDoubleLong2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleLong2DoubleHashTable copy = new DoubleLong2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleLong2DoubleTable(copy);
    }

    public static DoubleLong2DoubleTable wrap(DoubleLong2DoubleTable target) {
        if (target instanceof ImmutableDoubleLong2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleLong2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(double row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(double row, long column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(double row, long column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(double row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(double row, long column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(double row, long column, DoubleLongToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleLongDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleLong2DoubleTableCursor cursor() {
        DoubleLong2DoubleTableCursor cursor = delegate.cursor();
        return new DoubleLong2DoubleTableCursor() {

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
            public long column() {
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
