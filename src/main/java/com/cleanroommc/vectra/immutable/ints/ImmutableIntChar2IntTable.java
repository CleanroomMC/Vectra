/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntCharIntConsumer;
import com.cleanroommc.vectra.api.function.IntCharToIntFunction;
import com.cleanroommc.vectra.api.table.ints.IntChar2IntTable;
import com.cleanroommc.vectra.api.table.ints.IntChar2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntChar2IntHashTable;

public final class ImmutableIntChar2IntTable implements IntChar2IntTable, Immutable {

    private static final IntChar2IntTable EMPTY = new ImmutableIntChar2IntTable(new IntChar2IntHashTable());

    private final IntChar2IntTable delegate;

    private ImmutableIntChar2IntTable(IntChar2IntTable delegate) {
        this.delegate = delegate;
    }

    public static IntChar2IntTable of() {
        return EMPTY;
    }

    public static IntChar2IntTable copyOf(IntChar2IntTable source) {
        if (source instanceof ImmutableIntChar2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntChar2IntHashTable copy = new IntChar2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntChar2IntTable(copy);
    }

    public static IntChar2IntTable wrap(IntChar2IntTable target) {
        if (target instanceof ImmutableIntChar2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntChar2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(int row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(int row, char column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(int row, char column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(int row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(int row, char column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(int row, char column, IntCharToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntCharIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntChar2IntTableCursor cursor() {
        IntChar2IntTableCursor cursor = delegate.cursor();
        return new IntChar2IntTableCursor() {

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
            public int row() {
                return cursor.row();
            }

            @Override
            public char column() {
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
