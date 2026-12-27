/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongIntIntConsumer;
import com.cleanroommc.vectra.api.function.LongIntToIntFunction;
import com.cleanroommc.vectra.api.table.longs.LongInt2IntTable;
import com.cleanroommc.vectra.api.table.longs.LongInt2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongInt2IntHashTable;

public final class ImmutableLongInt2IntTable implements LongInt2IntTable, Immutable {

    private static final LongInt2IntTable EMPTY = new ImmutableLongInt2IntTable(new LongInt2IntHashTable());

    private final LongInt2IntTable delegate;

    private ImmutableLongInt2IntTable(LongInt2IntTable delegate) {
        this.delegate = delegate;
    }

    public static LongInt2IntTable of() {
        return EMPTY;
    }

    public static LongInt2IntTable copyOf(LongInt2IntTable source) {
        if (source instanceof ImmutableLongInt2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongInt2IntHashTable copy = new LongInt2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongInt2IntTable(copy);
    }

    public static LongInt2IntTable wrap(LongInt2IntTable target) {
        if (target instanceof ImmutableLongInt2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongInt2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(long row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(long row, int column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(long row, int column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(long row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(long row, int column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(long row, int column, LongIntToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongIntIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongInt2IntTableCursor cursor() {
        LongInt2IntTableCursor cursor = delegate.cursor();
        return new LongInt2IntTableCursor() {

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
