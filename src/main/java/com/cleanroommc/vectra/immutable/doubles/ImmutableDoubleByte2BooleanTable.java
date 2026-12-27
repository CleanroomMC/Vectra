/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleByteBooleanConsumer;
import com.cleanroommc.vectra.api.function.DoubleByteToBooleanFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleByte2BooleanTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleByte2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleByte2BooleanHashTable;

public final class ImmutableDoubleByte2BooleanTable implements DoubleByte2BooleanTable, Immutable {

    private static final DoubleByte2BooleanTable EMPTY = new ImmutableDoubleByte2BooleanTable(new DoubleByte2BooleanHashTable());

    private final DoubleByte2BooleanTable delegate;

    private ImmutableDoubleByte2BooleanTable(DoubleByte2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleByte2BooleanTable of() {
        return EMPTY;
    }

    public static DoubleByte2BooleanTable copyOf(DoubleByte2BooleanTable source) {
        if (source instanceof ImmutableDoubleByte2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleByte2BooleanHashTable copy = new DoubleByte2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleByte2BooleanTable(copy);
    }

    public static DoubleByte2BooleanTable wrap(DoubleByte2BooleanTable target) {
        if (target instanceof ImmutableDoubleByte2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleByte2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(double row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(double row, byte column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(double row, byte column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(double row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(double row, byte column, DoubleByteToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleByteBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleByte2BooleanTableCursor cursor() {
        DoubleByte2BooleanTableCursor cursor = delegate.cursor();
        return new DoubleByte2BooleanTableCursor() {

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
            public boolean value() {
                return cursor.value();
            }

            @Override
            public void value(boolean value) {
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
