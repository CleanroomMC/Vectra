/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongLongCharConsumer;
import com.cleanroommc.vectra.api.function.LongLongToCharFunction;
import com.cleanroommc.vectra.api.table.longs.LongLong2CharTable;
import com.cleanroommc.vectra.api.table.longs.LongLong2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongLong2CharHashTable;

public final class ImmutableLongLong2CharTable implements LongLong2CharTable, Immutable {

    private static final LongLong2CharTable EMPTY = new ImmutableLongLong2CharTable(new LongLong2CharHashTable());

    private final LongLong2CharTable delegate;

    private ImmutableLongLong2CharTable(LongLong2CharTable delegate) {
        this.delegate = delegate;
    }

    public static LongLong2CharTable of() {
        return EMPTY;
    }

    public static LongLong2CharTable copyOf(LongLong2CharTable source) {
        if (source instanceof ImmutableLongLong2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongLong2CharHashTable copy = new LongLong2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongLong2CharTable(copy);
    }

    public static LongLong2CharTable wrap(LongLong2CharTable target) {
        if (target instanceof ImmutableLongLong2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongLong2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(long row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(long row, long column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(long row, long column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(long row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(long row, long column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(long row, long column, LongLongToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongLongCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongLong2CharTableCursor cursor() {
        LongLong2CharTableCursor cursor = delegate.cursor();
        return new LongLong2CharTableCursor() {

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
