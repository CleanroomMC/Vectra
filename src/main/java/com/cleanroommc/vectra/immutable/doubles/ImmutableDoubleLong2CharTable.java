/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleLongCharConsumer;
import com.cleanroommc.vectra.api.function.DoubleLongToCharFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleLong2CharTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleLong2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleLong2CharHashTable;

public final class ImmutableDoubleLong2CharTable implements DoubleLong2CharTable, Immutable {

    private static final DoubleLong2CharTable EMPTY = new ImmutableDoubleLong2CharTable(new DoubleLong2CharHashTable());

    private final DoubleLong2CharTable delegate;

    private ImmutableDoubleLong2CharTable(DoubleLong2CharTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleLong2CharTable of() {
        return EMPTY;
    }

    public static DoubleLong2CharTable copyOf(DoubleLong2CharTable source) {
        if (source instanceof ImmutableDoubleLong2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleLong2CharHashTable copy = new DoubleLong2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleLong2CharTable(copy);
    }

    public static DoubleLong2CharTable wrap(DoubleLong2CharTable target) {
        if (target instanceof ImmutableDoubleLong2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleLong2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(double row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(double row, long column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(double row, long column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(double row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(double row, long column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(double row, long column, DoubleLongToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleLongCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleLong2CharTableCursor cursor() {
        DoubleLong2CharTableCursor cursor = delegate.cursor();
        return new DoubleLong2CharTableCursor() {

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
            public char value() {
                return cursor.value();
            }

            @Override
            public void value(char value) {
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
