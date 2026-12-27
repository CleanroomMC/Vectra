/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleLongBooleanConsumer;
import com.cleanroommc.vectra.api.function.DoubleLongToBooleanFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleLong2BooleanTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleLong2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleLong2BooleanHashTable;

public final class ImmutableDoubleLong2BooleanTable implements DoubleLong2BooleanTable, Immutable {

    private static final DoubleLong2BooleanTable EMPTY = new ImmutableDoubleLong2BooleanTable(new DoubleLong2BooleanHashTable());

    private final DoubleLong2BooleanTable delegate;

    private ImmutableDoubleLong2BooleanTable(DoubleLong2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleLong2BooleanTable of() {
        return EMPTY;
    }

    public static DoubleLong2BooleanTable copyOf(DoubleLong2BooleanTable source) {
        if (source instanceof ImmutableDoubleLong2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleLong2BooleanHashTable copy = new DoubleLong2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleLong2BooleanTable(copy);
    }

    public static DoubleLong2BooleanTable wrap(DoubleLong2BooleanTable target) {
        if (target instanceof ImmutableDoubleLong2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleLong2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(double row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(double row, long column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(double row, long column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(double row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(double row, long column, DoubleLongToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleLongBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleLong2BooleanTableCursor cursor() {
        DoubleLong2BooleanTableCursor cursor = delegate.cursor();
        return new DoubleLong2BooleanTableCursor() {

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
