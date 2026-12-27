/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortLongCharConsumer;
import com.cleanroommc.vectra.api.function.ShortLongToCharFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortLong2CharTable;
import com.cleanroommc.vectra.api.table.shorts.ShortLong2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortLong2CharHashTable;

public final class ImmutableShortLong2CharTable implements ShortLong2CharTable, Immutable {

    private static final ShortLong2CharTable EMPTY = new ImmutableShortLong2CharTable(new ShortLong2CharHashTable());

    private final ShortLong2CharTable delegate;

    private ImmutableShortLong2CharTable(ShortLong2CharTable delegate) {
        this.delegate = delegate;
    }

    public static ShortLong2CharTable of() {
        return EMPTY;
    }

    public static ShortLong2CharTable copyOf(ShortLong2CharTable source) {
        if (source instanceof ImmutableShortLong2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortLong2CharHashTable copy = new ShortLong2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortLong2CharTable(copy);
    }

    public static ShortLong2CharTable wrap(ShortLong2CharTable target) {
        if (target instanceof ImmutableShortLong2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortLong2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(short row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(short row, long column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(short row, long column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(short row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(short row, long column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(short row, long column, ShortLongToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortLongCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortLong2CharTableCursor cursor() {
        ShortLong2CharTableCursor cursor = delegate.cursor();
        return new ShortLong2CharTableCursor() {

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
