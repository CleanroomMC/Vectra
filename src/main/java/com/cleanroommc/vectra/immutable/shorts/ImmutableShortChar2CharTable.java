/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortCharCharConsumer;
import com.cleanroommc.vectra.api.function.ShortCharToCharFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortChar2CharTable;
import com.cleanroommc.vectra.api.table.shorts.ShortChar2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortChar2CharHashTable;

public final class ImmutableShortChar2CharTable implements ShortChar2CharTable, Immutable {

    private static final ShortChar2CharTable EMPTY = new ImmutableShortChar2CharTable(new ShortChar2CharHashTable());

    private final ShortChar2CharTable delegate;

    private ImmutableShortChar2CharTable(ShortChar2CharTable delegate) {
        this.delegate = delegate;
    }

    public static ShortChar2CharTable of() {
        return EMPTY;
    }

    public static ShortChar2CharTable copyOf(ShortChar2CharTable source) {
        if (source instanceof ImmutableShortChar2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortChar2CharHashTable copy = new ShortChar2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortChar2CharTable(copy);
    }

    public static ShortChar2CharTable wrap(ShortChar2CharTable target) {
        if (target instanceof ImmutableShortChar2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortChar2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(short row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(short row, char column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(short row, char column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(short row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(short row, char column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(short row, char column, ShortCharToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortCharCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortChar2CharTableCursor cursor() {
        ShortChar2CharTableCursor cursor = delegate.cursor();
        return new ShortChar2CharTableCursor() {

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
