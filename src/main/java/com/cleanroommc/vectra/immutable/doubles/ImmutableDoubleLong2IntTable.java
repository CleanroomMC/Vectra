/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleLongIntConsumer;
import com.cleanroommc.vectra.api.function.DoubleLongToIntFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleLong2IntTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleLong2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleLong2IntHashTable;

public final class ImmutableDoubleLong2IntTable implements DoubleLong2IntTable, Immutable {

    private static final DoubleLong2IntTable EMPTY = new ImmutableDoubleLong2IntTable(new DoubleLong2IntHashTable());

    private final DoubleLong2IntTable delegate;

    private ImmutableDoubleLong2IntTable(DoubleLong2IntTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleLong2IntTable of() {
        return EMPTY;
    }

    public static DoubleLong2IntTable copyOf(DoubleLong2IntTable source) {
        if (source instanceof ImmutableDoubleLong2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleLong2IntHashTable copy = new DoubleLong2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleLong2IntTable(copy);
    }

    public static DoubleLong2IntTable wrap(DoubleLong2IntTable target) {
        if (target instanceof ImmutableDoubleLong2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleLong2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(double row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(double row, long column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(double row, long column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(double row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(double row, long column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(double row, long column, DoubleLongToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleLongIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleLong2IntTableCursor cursor() {
        DoubleLong2IntTableCursor cursor = delegate.cursor();
        return new DoubleLong2IntTableCursor() {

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
            public int value() {
                return cursor.value();
            }

            @Override
            public void value(int value) {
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
