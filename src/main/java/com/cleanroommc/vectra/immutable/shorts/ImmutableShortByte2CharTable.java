/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortByteCharConsumer;
import com.cleanroommc.vectra.api.function.ShortByteToCharFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortByte2CharTable;
import com.cleanroommc.vectra.api.table.shorts.ShortByte2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortByte2CharHashTable;

public final class ImmutableShortByte2CharTable implements ShortByte2CharTable, Immutable {

    private static final ShortByte2CharTable EMPTY = new ImmutableShortByte2CharTable(new ShortByte2CharHashTable());

    private final ShortByte2CharTable delegate;

    private ImmutableShortByte2CharTable(ShortByte2CharTable delegate) {
        this.delegate = delegate;
    }

    public static ShortByte2CharTable of() {
        return EMPTY;
    }

    public static ShortByte2CharTable copyOf(ShortByte2CharTable source) {
        if (source instanceof ImmutableShortByte2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortByte2CharHashTable copy = new ShortByte2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortByte2CharTable(copy);
    }

    public static ShortByte2CharTable wrap(ShortByte2CharTable target) {
        if (target instanceof ImmutableShortByte2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortByte2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(short row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(short row, byte column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(short row, byte column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(short row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(short row, byte column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(short row, byte column, ShortByteToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortByteCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortByte2CharTableCursor cursor() {
        ShortByte2CharTableCursor cursor = delegate.cursor();
        return new ShortByte2CharTableCursor() {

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
            public byte column() {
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
