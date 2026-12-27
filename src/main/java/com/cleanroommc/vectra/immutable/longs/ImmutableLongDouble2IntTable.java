/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongDoubleIntConsumer;
import com.cleanroommc.vectra.api.function.LongDoubleToIntFunction;
import com.cleanroommc.vectra.api.table.longs.LongDouble2IntTable;
import com.cleanroommc.vectra.api.table.longs.LongDouble2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongDouble2IntHashTable;

public final class ImmutableLongDouble2IntTable implements LongDouble2IntTable, Immutable {

    private static final LongDouble2IntTable EMPTY = new ImmutableLongDouble2IntTable(new LongDouble2IntHashTable());

    private final LongDouble2IntTable delegate;

    private ImmutableLongDouble2IntTable(LongDouble2IntTable delegate) {
        this.delegate = delegate;
    }

    public static LongDouble2IntTable of() {
        return EMPTY;
    }

    public static LongDouble2IntTable copyOf(LongDouble2IntTable source) {
        if (source instanceof ImmutableLongDouble2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongDouble2IntHashTable copy = new LongDouble2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongDouble2IntTable(copy);
    }

    public static LongDouble2IntTable wrap(LongDouble2IntTable target) {
        if (target instanceof ImmutableLongDouble2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongDouble2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(long row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(long row, double column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(long row, double column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(long row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(long row, double column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(long row, double column, LongDoubleToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongDoubleIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongDouble2IntTableCursor cursor() {
        LongDouble2IntTableCursor cursor = delegate.cursor();
        return new LongDouble2IntTableCursor() {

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
            public double column() {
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
