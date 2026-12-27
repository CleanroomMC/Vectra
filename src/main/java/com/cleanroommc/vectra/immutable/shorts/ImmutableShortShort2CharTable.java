/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortShortCharConsumer;
import com.cleanroommc.vectra.api.function.ShortShortToCharFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortShort2CharTable;
import com.cleanroommc.vectra.api.table.shorts.ShortShort2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortShort2CharHashTable;

public final class ImmutableShortShort2CharTable implements ShortShort2CharTable, Immutable {

    private static final ShortShort2CharTable EMPTY = new ImmutableShortShort2CharTable(new ShortShort2CharHashTable());

    private final ShortShort2CharTable delegate;

    private ImmutableShortShort2CharTable(ShortShort2CharTable delegate) {
        this.delegate = delegate;
    }

    public static ShortShort2CharTable of() {
        return EMPTY;
    }

    public static ShortShort2CharTable copyOf(ShortShort2CharTable source) {
        if (source instanceof ImmutableShortShort2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortShort2CharHashTable copy = new ShortShort2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortShort2CharTable(copy);
    }

    public static ShortShort2CharTable wrap(ShortShort2CharTable target) {
        if (target instanceof ImmutableShortShort2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortShort2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(short row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(short row, short column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(short row, short column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(short row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(short row, short column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(short row, short column, ShortShortToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortShortCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortShort2CharTableCursor cursor() {
        ShortShort2CharTableCursor cursor = delegate.cursor();
        return new ShortShort2CharTableCursor() {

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
