/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortLongIntConsumer;
import com.cleanroommc.vectra.api.function.ShortLongToIntFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortLong2IntTable;
import com.cleanroommc.vectra.api.table.shorts.ShortLong2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortLong2IntHashTable;

public final class ImmutableShortLong2IntTable implements ShortLong2IntTable, Immutable {

    private static final ShortLong2IntTable EMPTY = new ImmutableShortLong2IntTable(new ShortLong2IntHashTable());

    private final ShortLong2IntTable delegate;

    private ImmutableShortLong2IntTable(ShortLong2IntTable delegate) {
        this.delegate = delegate;
    }

    public static ShortLong2IntTable of() {
        return EMPTY;
    }

    public static ShortLong2IntTable copyOf(ShortLong2IntTable source) {
        if (source instanceof ImmutableShortLong2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortLong2IntHashTable copy = new ShortLong2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortLong2IntTable(copy);
    }

    public static ShortLong2IntTable wrap(ShortLong2IntTable target) {
        if (target instanceof ImmutableShortLong2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortLong2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(short row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(short row, long column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(short row, long column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(short row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(short row, long column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(short row, long column, ShortLongToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortLongIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortLong2IntTableCursor cursor() {
        ShortLong2IntTableCursor cursor = delegate.cursor();
        return new ShortLong2IntTableCursor() {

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
            public short row() {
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
