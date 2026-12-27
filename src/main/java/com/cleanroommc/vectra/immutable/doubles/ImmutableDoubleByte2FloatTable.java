/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleByteFloatConsumer;
import com.cleanroommc.vectra.api.function.DoubleByteToFloatFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleByte2FloatTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleByte2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleByte2FloatHashTable;

public final class ImmutableDoubleByte2FloatTable implements DoubleByte2FloatTable, Immutable {

    private static final DoubleByte2FloatTable EMPTY = new ImmutableDoubleByte2FloatTable(new DoubleByte2FloatHashTable());

    private final DoubleByte2FloatTable delegate;

    private ImmutableDoubleByte2FloatTable(DoubleByte2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleByte2FloatTable of() {
        return EMPTY;
    }

    public static DoubleByte2FloatTable copyOf(DoubleByte2FloatTable source) {
        if (source instanceof ImmutableDoubleByte2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleByte2FloatHashTable copy = new DoubleByte2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleByte2FloatTable(copy);
    }

    public static DoubleByte2FloatTable wrap(DoubleByte2FloatTable target) {
        if (target instanceof ImmutableDoubleByte2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleByte2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(double row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(double row, byte column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(double row, byte column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(double row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(double row, byte column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(double row, byte column, DoubleByteToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleByteFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleByte2FloatTableCursor cursor() {
        DoubleByte2FloatTableCursor cursor = delegate.cursor();
        return new DoubleByte2FloatTableCursor() {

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
            public byte column() {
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
