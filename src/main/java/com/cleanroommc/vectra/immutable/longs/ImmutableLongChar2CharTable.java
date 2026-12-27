/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongCharCharConsumer;
import com.cleanroommc.vectra.api.function.LongCharToCharFunction;
import com.cleanroommc.vectra.api.table.longs.LongChar2CharTable;
import com.cleanroommc.vectra.api.table.longs.LongChar2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongChar2CharHashTable;

public final class ImmutableLongChar2CharTable implements LongChar2CharTable, Immutable {

    private static final LongChar2CharTable EMPTY = new ImmutableLongChar2CharTable(new LongChar2CharHashTable());

    private final LongChar2CharTable delegate;

    private ImmutableLongChar2CharTable(LongChar2CharTable delegate) {
        this.delegate = delegate;
    }

    public static LongChar2CharTable of() {
        return EMPTY;
    }

    public static LongChar2CharTable copyOf(LongChar2CharTable source) {
        if (source instanceof ImmutableLongChar2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongChar2CharHashTable copy = new LongChar2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongChar2CharTable(copy);
    }

    public static LongChar2CharTable wrap(LongChar2CharTable target) {
        if (target instanceof ImmutableLongChar2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongChar2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(long row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(long row, char column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(long row, char column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(long row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(long row, char column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(long row, char column, LongCharToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongCharCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongChar2CharTableCursor cursor() {
        LongChar2CharTableCursor cursor = delegate.cursor();
        return new LongChar2CharTableCursor() {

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
