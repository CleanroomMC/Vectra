/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleLongShortConsumer;
import com.cleanroommc.vectra.api.function.DoubleLongToShortFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleLong2ShortTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleLong2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleLong2ShortHashTable;

public final class ImmutableDoubleLong2ShortTable implements DoubleLong2ShortTable, Immutable {

    private static final DoubleLong2ShortTable EMPTY = new ImmutableDoubleLong2ShortTable(new DoubleLong2ShortHashTable());

    private final DoubleLong2ShortTable delegate;

    private ImmutableDoubleLong2ShortTable(DoubleLong2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleLong2ShortTable of() {
        return EMPTY;
    }

    public static DoubleLong2ShortTable copyOf(DoubleLong2ShortTable source) {
        if (source instanceof ImmutableDoubleLong2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleLong2ShortHashTable copy = new DoubleLong2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleLong2ShortTable(copy);
    }

    public static DoubleLong2ShortTable wrap(DoubleLong2ShortTable target) {
        if (target instanceof ImmutableDoubleLong2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleLong2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(double row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(double row, long column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(double row, long column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(double row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(double row, long column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(double row, long column, DoubleLongToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleLongShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleLong2ShortTableCursor cursor() {
        DoubleLong2ShortTableCursor cursor = delegate.cursor();
        return new DoubleLong2ShortTableCursor() {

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
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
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
