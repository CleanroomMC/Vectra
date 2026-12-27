/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortShortIntConsumer;
import com.cleanroommc.vectra.api.function.ShortShortToIntFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortShort2IntTable;
import com.cleanroommc.vectra.api.table.shorts.ShortShort2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortShort2IntHashTable;

public final class ImmutableShortShort2IntTable implements ShortShort2IntTable, Immutable {

    private static final ShortShort2IntTable EMPTY = new ImmutableShortShort2IntTable(new ShortShort2IntHashTable());

    private final ShortShort2IntTable delegate;

    private ImmutableShortShort2IntTable(ShortShort2IntTable delegate) {
        this.delegate = delegate;
    }

    public static ShortShort2IntTable of() {
        return EMPTY;
    }

    public static ShortShort2IntTable copyOf(ShortShort2IntTable source) {
        if (source instanceof ImmutableShortShort2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortShort2IntHashTable copy = new ShortShort2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortShort2IntTable(copy);
    }

    public static ShortShort2IntTable wrap(ShortShort2IntTable target) {
        if (target instanceof ImmutableShortShort2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortShort2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(short row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(short row, short column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(short row, short column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(short row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(short row, short column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(short row, short column, ShortShortToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortShortIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortShort2IntTableCursor cursor() {
        ShortShort2IntTableCursor cursor = delegate.cursor();
        return new ShortShort2IntTableCursor() {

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
