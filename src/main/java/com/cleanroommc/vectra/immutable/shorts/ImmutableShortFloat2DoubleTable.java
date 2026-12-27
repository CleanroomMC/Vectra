/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortFloatDoubleConsumer;
import com.cleanroommc.vectra.api.function.ShortFloatToDoubleFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortFloat2DoubleTable;
import com.cleanroommc.vectra.api.table.shorts.ShortFloat2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortFloat2DoubleHashTable;

public final class ImmutableShortFloat2DoubleTable implements ShortFloat2DoubleTable, Immutable {

    private static final ShortFloat2DoubleTable EMPTY = new ImmutableShortFloat2DoubleTable(new ShortFloat2DoubleHashTable());

    private final ShortFloat2DoubleTable delegate;

    private ImmutableShortFloat2DoubleTable(ShortFloat2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static ShortFloat2DoubleTable of() {
        return EMPTY;
    }

    public static ShortFloat2DoubleTable copyOf(ShortFloat2DoubleTable source) {
        if (source instanceof ImmutableShortFloat2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortFloat2DoubleHashTable copy = new ShortFloat2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortFloat2DoubleTable(copy);
    }

    public static ShortFloat2DoubleTable wrap(ShortFloat2DoubleTable target) {
        if (target instanceof ImmutableShortFloat2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortFloat2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(short row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(short row, float column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(short row, float column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(short row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(short row, float column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(short row, float column, ShortFloatToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortFloatDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortFloat2DoubleTableCursor cursor() {
        ShortFloat2DoubleTableCursor cursor = delegate.cursor();
        return new ShortFloat2DoubleTableCursor() {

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
            public short row() {
                return cursor.row();
            }

            @Override
            public float column() {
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
