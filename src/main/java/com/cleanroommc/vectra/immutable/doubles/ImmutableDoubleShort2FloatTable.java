/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleShortFloatConsumer;
import com.cleanroommc.vectra.api.function.DoubleShortToFloatFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleShort2FloatTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleShort2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleShort2FloatHashTable;

public final class ImmutableDoubleShort2FloatTable implements DoubleShort2FloatTable, Immutable {

    private static final DoubleShort2FloatTable EMPTY = new ImmutableDoubleShort2FloatTable(new DoubleShort2FloatHashTable());

    private final DoubleShort2FloatTable delegate;

    private ImmutableDoubleShort2FloatTable(DoubleShort2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleShort2FloatTable of() {
        return EMPTY;
    }

    public static DoubleShort2FloatTable copyOf(DoubleShort2FloatTable source) {
        if (source instanceof ImmutableDoubleShort2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleShort2FloatHashTable copy = new DoubleShort2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleShort2FloatTable(copy);
    }

    public static DoubleShort2FloatTable wrap(DoubleShort2FloatTable target) {
        if (target instanceof ImmutableDoubleShort2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleShort2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(double row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(double row, short column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(double row, short column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(double row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(double row, short column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(double row, short column, DoubleShortToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleShortFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleShort2FloatTableCursor cursor() {
        DoubleShort2FloatTableCursor cursor = delegate.cursor();
        return new DoubleShort2FloatTableCursor() {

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
            public float value() {
                return cursor.value();
            }

            @Override
            public void value(float value) {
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
