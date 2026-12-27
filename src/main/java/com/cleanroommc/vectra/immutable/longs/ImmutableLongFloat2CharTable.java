/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongFloatCharConsumer;
import com.cleanroommc.vectra.api.function.LongFloatToCharFunction;
import com.cleanroommc.vectra.api.table.longs.LongFloat2CharTable;
import com.cleanroommc.vectra.api.table.longs.LongFloat2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongFloat2CharHashTable;

public final class ImmutableLongFloat2CharTable implements LongFloat2CharTable, Immutable {

    private static final LongFloat2CharTable EMPTY = new ImmutableLongFloat2CharTable(new LongFloat2CharHashTable());

    private final LongFloat2CharTable delegate;

    private ImmutableLongFloat2CharTable(LongFloat2CharTable delegate) {
        this.delegate = delegate;
    }

    public static LongFloat2CharTable of() {
        return EMPTY;
    }

    public static LongFloat2CharTable copyOf(LongFloat2CharTable source) {
        if (source instanceof ImmutableLongFloat2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongFloat2CharHashTable copy = new LongFloat2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongFloat2CharTable(copy);
    }

    public static LongFloat2CharTable wrap(LongFloat2CharTable target) {
        if (target instanceof ImmutableLongFloat2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongFloat2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(long row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(long row, float column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(long row, float column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(long row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(long row, float column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(long row, float column, LongFloatToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongFloatCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongFloat2CharTableCursor cursor() {
        LongFloat2CharTableCursor cursor = delegate.cursor();
        return new LongFloat2CharTableCursor() {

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
            public float column() {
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
