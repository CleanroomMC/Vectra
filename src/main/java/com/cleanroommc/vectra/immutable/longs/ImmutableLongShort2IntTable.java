/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongShortIntConsumer;
import com.cleanroommc.vectra.api.function.LongShortToIntFunction;
import com.cleanroommc.vectra.api.table.longs.LongShort2IntTable;
import com.cleanroommc.vectra.api.table.longs.LongShort2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongShort2IntHashTable;

public final class ImmutableLongShort2IntTable implements LongShort2IntTable, Immutable {

    private static final LongShort2IntTable EMPTY = new ImmutableLongShort2IntTable(new LongShort2IntHashTable());

    private final LongShort2IntTable delegate;

    private ImmutableLongShort2IntTable(LongShort2IntTable delegate) {
        this.delegate = delegate;
    }

    public static LongShort2IntTable of() {
        return EMPTY;
    }

    public static LongShort2IntTable copyOf(LongShort2IntTable source) {
        if (source instanceof ImmutableLongShort2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongShort2IntHashTable copy = new LongShort2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongShort2IntTable(copy);
    }

    public static LongShort2IntTable wrap(LongShort2IntTable target) {
        if (target instanceof ImmutableLongShort2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongShort2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(long row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(long row, short column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(long row, short column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(long row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(long row, short column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(long row, short column, LongShortToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongShortIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongShort2IntTableCursor cursor() {
        LongShort2IntTableCursor cursor = delegate.cursor();
        return new LongShort2IntTableCursor() {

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
