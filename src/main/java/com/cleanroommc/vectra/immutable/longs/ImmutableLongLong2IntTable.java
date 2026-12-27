/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongLongIntConsumer;
import com.cleanroommc.vectra.api.function.LongLongToIntFunction;
import com.cleanroommc.vectra.api.table.longs.LongLong2IntTable;
import com.cleanroommc.vectra.api.table.longs.LongLong2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongLong2IntHashTable;

public final class ImmutableLongLong2IntTable implements LongLong2IntTable, Immutable {

    private static final LongLong2IntTable EMPTY = new ImmutableLongLong2IntTable(new LongLong2IntHashTable());

    private final LongLong2IntTable delegate;

    private ImmutableLongLong2IntTable(LongLong2IntTable delegate) {
        this.delegate = delegate;
    }

    public static LongLong2IntTable of() {
        return EMPTY;
    }

    public static LongLong2IntTable copyOf(LongLong2IntTable source) {
        if (source instanceof ImmutableLongLong2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongLong2IntHashTable copy = new LongLong2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongLong2IntTable(copy);
    }

    public static LongLong2IntTable wrap(LongLong2IntTable target) {
        if (target instanceof ImmutableLongLong2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongLong2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(long row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(long row, long column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(long row, long column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(long row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(long row, long column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(long row, long column, LongLongToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongLongIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongLong2IntTableCursor cursor() {
        LongLong2IntTableCursor cursor = delegate.cursor();
        return new LongLong2IntTableCursor() {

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
