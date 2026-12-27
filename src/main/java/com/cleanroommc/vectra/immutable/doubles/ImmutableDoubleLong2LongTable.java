/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleLongLongConsumer;
import com.cleanroommc.vectra.api.function.DoubleLongToLongFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleLong2LongTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleLong2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleLong2LongHashTable;

public final class ImmutableDoubleLong2LongTable implements DoubleLong2LongTable, Immutable {

    private static final DoubleLong2LongTable EMPTY = new ImmutableDoubleLong2LongTable(new DoubleLong2LongHashTable());

    private final DoubleLong2LongTable delegate;

    private ImmutableDoubleLong2LongTable(DoubleLong2LongTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleLong2LongTable of() {
        return EMPTY;
    }

    public static DoubleLong2LongTable copyOf(DoubleLong2LongTable source) {
        if (source instanceof ImmutableDoubleLong2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleLong2LongHashTable copy = new DoubleLong2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleLong2LongTable(copy);
    }

    public static DoubleLong2LongTable wrap(DoubleLong2LongTable target) {
        if (target instanceof ImmutableDoubleLong2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleLong2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(double row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(double row, long column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(double row, long column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(double row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(double row, long column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(double row, long column, DoubleLongToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleLongLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleLong2LongTableCursor cursor() {
        DoubleLong2LongTableCursor cursor = delegate.cursor();
        return new DoubleLong2LongTableCursor() {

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
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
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
