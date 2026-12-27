/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortIntCharConsumer;
import com.cleanroommc.vectra.api.function.ShortIntToCharFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortInt2CharTable;
import com.cleanroommc.vectra.api.table.shorts.ShortInt2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortInt2CharHashTable;

public final class ImmutableShortInt2CharTable implements ShortInt2CharTable, Immutable {

    private static final ShortInt2CharTable EMPTY = new ImmutableShortInt2CharTable(new ShortInt2CharHashTable());

    private final ShortInt2CharTable delegate;

    private ImmutableShortInt2CharTable(ShortInt2CharTable delegate) {
        this.delegate = delegate;
    }

    public static ShortInt2CharTable of() {
        return EMPTY;
    }

    public static ShortInt2CharTable copyOf(ShortInt2CharTable source) {
        if (source instanceof ImmutableShortInt2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortInt2CharHashTable copy = new ShortInt2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortInt2CharTable(copy);
    }

    public static ShortInt2CharTable wrap(ShortInt2CharTable target) {
        if (target instanceof ImmutableShortInt2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortInt2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(short row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(short row, int column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(short row, int column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(short row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(short row, int column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(short row, int column, ShortIntToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortIntCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortInt2CharTableCursor cursor() {
        ShortInt2CharTableCursor cursor = delegate.cursor();
        return new ShortInt2CharTableCursor() {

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
            public int column() {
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
