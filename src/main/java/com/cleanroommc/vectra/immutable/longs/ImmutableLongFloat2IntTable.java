/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongFloatIntConsumer;
import com.cleanroommc.vectra.api.function.LongFloatToIntFunction;
import com.cleanroommc.vectra.api.table.longs.LongFloat2IntTable;
import com.cleanroommc.vectra.api.table.longs.LongFloat2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongFloat2IntHashTable;

public final class ImmutableLongFloat2IntTable implements LongFloat2IntTable, Immutable {

    private static final LongFloat2IntTable EMPTY = new ImmutableLongFloat2IntTable(new LongFloat2IntHashTable());

    private final LongFloat2IntTable delegate;

    private ImmutableLongFloat2IntTable(LongFloat2IntTable delegate) {
        this.delegate = delegate;
    }

    public static LongFloat2IntTable of() {
        return EMPTY;
    }

    public static LongFloat2IntTable copyOf(LongFloat2IntTable source) {
        if (source instanceof ImmutableLongFloat2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongFloat2IntHashTable copy = new LongFloat2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongFloat2IntTable(copy);
    }

    public static LongFloat2IntTable wrap(LongFloat2IntTable target) {
        if (target instanceof ImmutableLongFloat2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongFloat2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(long row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(long row, float column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(long row, float column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(long row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(long row, float column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(long row, float column, LongFloatToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongFloatIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongFloat2IntTableCursor cursor() {
        LongFloat2IntTableCursor cursor = delegate.cursor();
        return new LongFloat2IntTableCursor() {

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
