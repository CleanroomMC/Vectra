/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongShortCharConsumer;
import com.cleanroommc.vectra.api.function.LongShortToCharFunction;
import com.cleanroommc.vectra.api.table.longs.LongShort2CharTable;
import com.cleanroommc.vectra.api.table.longs.LongShort2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongShort2CharHashTable;

public final class ImmutableLongShort2CharTable implements LongShort2CharTable, Immutable {

    private static final LongShort2CharTable EMPTY = new ImmutableLongShort2CharTable(new LongShort2CharHashTable());

    private final LongShort2CharTable delegate;

    private ImmutableLongShort2CharTable(LongShort2CharTable delegate) {
        this.delegate = delegate;
    }

    public static LongShort2CharTable of() {
        return EMPTY;
    }

    public static LongShort2CharTable copyOf(LongShort2CharTable source) {
        if (source instanceof ImmutableLongShort2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongShort2CharHashTable copy = new LongShort2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongShort2CharTable(copy);
    }

    public static LongShort2CharTable wrap(LongShort2CharTable target) {
        if (target instanceof ImmutableLongShort2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongShort2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(long row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(long row, short column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(long row, short column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(long row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(long row, short column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(long row, short column, LongShortToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongShortCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongShort2CharTableCursor cursor() {
        LongShort2CharTableCursor cursor = delegate.cursor();
        return new LongShort2CharTableCursor() {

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
            public short column() {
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
