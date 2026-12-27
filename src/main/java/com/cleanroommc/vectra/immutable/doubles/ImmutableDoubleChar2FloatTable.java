/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleCharFloatConsumer;
import com.cleanroommc.vectra.api.function.DoubleCharToFloatFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleChar2FloatTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleChar2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleChar2FloatHashTable;

public final class ImmutableDoubleChar2FloatTable implements DoubleChar2FloatTable, Immutable {

    private static final DoubleChar2FloatTable EMPTY = new ImmutableDoubleChar2FloatTable(new DoubleChar2FloatHashTable());

    private final DoubleChar2FloatTable delegate;

    private ImmutableDoubleChar2FloatTable(DoubleChar2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleChar2FloatTable of() {
        return EMPTY;
    }

    public static DoubleChar2FloatTable copyOf(DoubleChar2FloatTable source) {
        if (source instanceof ImmutableDoubleChar2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleChar2FloatHashTable copy = new DoubleChar2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleChar2FloatTable(copy);
    }

    public static DoubleChar2FloatTable wrap(DoubleChar2FloatTable target) {
        if (target instanceof ImmutableDoubleChar2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleChar2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(double row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(double row, char column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(double row, char column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(double row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(double row, char column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(double row, char column, DoubleCharToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleCharFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleChar2FloatTableCursor cursor() {
        DoubleChar2FloatTableCursor cursor = delegate.cursor();
        return new DoubleChar2FloatTableCursor() {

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
