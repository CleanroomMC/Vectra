/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortCharIntConsumer;
import com.cleanroommc.vectra.api.function.ShortCharToIntFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortChar2IntTable;
import com.cleanroommc.vectra.api.table.shorts.ShortChar2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortChar2IntHashTable;

public final class ImmutableShortChar2IntTable implements ShortChar2IntTable, Immutable {

    private static final ShortChar2IntTable EMPTY = new ImmutableShortChar2IntTable(new ShortChar2IntHashTable());

    private final ShortChar2IntTable delegate;

    private ImmutableShortChar2IntTable(ShortChar2IntTable delegate) {
        this.delegate = delegate;
    }

    public static ShortChar2IntTable of() {
        return EMPTY;
    }

    public static ShortChar2IntTable copyOf(ShortChar2IntTable source) {
        if (source instanceof ImmutableShortChar2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortChar2IntHashTable copy = new ShortChar2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortChar2IntTable(copy);
    }

    public static ShortChar2IntTable wrap(ShortChar2IntTable target) {
        if (target instanceof ImmutableShortChar2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortChar2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(short row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(short row, char column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(short row, char column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(short row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(short row, char column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(short row, char column, ShortCharToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortCharIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortChar2IntTableCursor cursor() {
        ShortChar2IntTableCursor cursor = delegate.cursor();
        return new ShortChar2IntTableCursor() {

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
            public char column() {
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
