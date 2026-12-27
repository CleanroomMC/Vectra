/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongCharIntConsumer;
import com.cleanroommc.vectra.api.function.LongCharToIntFunction;
import com.cleanroommc.vectra.api.table.longs.LongChar2IntTable;
import com.cleanroommc.vectra.api.table.longs.LongChar2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongChar2IntHashTable;

public final class ImmutableLongChar2IntTable implements LongChar2IntTable, Immutable {

    private static final LongChar2IntTable EMPTY = new ImmutableLongChar2IntTable(new LongChar2IntHashTable());

    private final LongChar2IntTable delegate;

    private ImmutableLongChar2IntTable(LongChar2IntTable delegate) {
        this.delegate = delegate;
    }

    public static LongChar2IntTable of() {
        return EMPTY;
    }

    public static LongChar2IntTable copyOf(LongChar2IntTable source) {
        if (source instanceof ImmutableLongChar2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongChar2IntHashTable copy = new LongChar2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongChar2IntTable(copy);
    }

    public static LongChar2IntTable wrap(LongChar2IntTable target) {
        if (target instanceof ImmutableLongChar2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongChar2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(long row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(long row, char column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(long row, char column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(long row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(long row, char column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(long row, char column, LongCharToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongCharIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongChar2IntTableCursor cursor() {
        LongChar2IntTableCursor cursor = delegate.cursor();
        return new LongChar2IntTableCursor() {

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
            public long row() {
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
