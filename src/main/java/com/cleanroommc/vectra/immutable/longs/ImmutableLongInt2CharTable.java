/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongIntCharConsumer;
import com.cleanroommc.vectra.api.function.LongIntToCharFunction;
import com.cleanroommc.vectra.api.table.longs.LongInt2CharTable;
import com.cleanroommc.vectra.api.table.longs.LongInt2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongInt2CharHashTable;

public final class ImmutableLongInt2CharTable implements LongInt2CharTable, Immutable {

    private static final LongInt2CharTable EMPTY = new ImmutableLongInt2CharTable(new LongInt2CharHashTable());

    private final LongInt2CharTable delegate;

    private ImmutableLongInt2CharTable(LongInt2CharTable delegate) {
        this.delegate = delegate;
    }

    public static LongInt2CharTable of() {
        return EMPTY;
    }

    public static LongInt2CharTable copyOf(LongInt2CharTable source) {
        if (source instanceof ImmutableLongInt2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongInt2CharHashTable copy = new LongInt2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongInt2CharTable(copy);
    }

    public static LongInt2CharTable wrap(LongInt2CharTable target) {
        if (target instanceof ImmutableLongInt2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongInt2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(long row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(long row, int column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(long row, int column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(long row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(long row, int column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(long row, int column, LongIntToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongIntCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongInt2CharTableCursor cursor() {
        LongInt2CharTableCursor cursor = delegate.cursor();
        return new LongInt2CharTableCursor() {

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
            public int column() {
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
