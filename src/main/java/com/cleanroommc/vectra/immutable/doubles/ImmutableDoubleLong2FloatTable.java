/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleLongFloatConsumer;
import com.cleanroommc.vectra.api.function.DoubleLongToFloatFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleLong2FloatTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleLong2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleLong2FloatHashTable;

public final class ImmutableDoubleLong2FloatTable implements DoubleLong2FloatTable, Immutable {

    private static final DoubleLong2FloatTable EMPTY = new ImmutableDoubleLong2FloatTable(new DoubleLong2FloatHashTable());

    private final DoubleLong2FloatTable delegate;

    private ImmutableDoubleLong2FloatTable(DoubleLong2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleLong2FloatTable of() {
        return EMPTY;
    }

    public static DoubleLong2FloatTable copyOf(DoubleLong2FloatTable source) {
        if (source instanceof ImmutableDoubleLong2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleLong2FloatHashTable copy = new DoubleLong2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleLong2FloatTable(copy);
    }

    public static DoubleLong2FloatTable wrap(DoubleLong2FloatTable target) {
        if (target instanceof ImmutableDoubleLong2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleLong2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(double row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(double row, long column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(double row, long column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(double row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(double row, long column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(double row, long column, DoubleLongToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleLongFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleLong2FloatTableCursor cursor() {
        DoubleLong2FloatTableCursor cursor = delegate.cursor();
        return new DoubleLong2FloatTableCursor() {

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
