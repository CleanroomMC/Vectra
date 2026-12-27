/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharByteBooleanConsumer;
import com.cleanroommc.vectra.api.function.CharByteToBooleanFunction;
import com.cleanroommc.vectra.api.table.chars.CharByte2BooleanTable;
import com.cleanroommc.vectra.api.table.chars.CharByte2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharByte2BooleanHashTable;

public final class ImmutableCharByte2BooleanTable implements CharByte2BooleanTable, Immutable {

    private static final CharByte2BooleanTable EMPTY = new ImmutableCharByte2BooleanTable(new CharByte2BooleanHashTable());

    private final CharByte2BooleanTable delegate;

    private ImmutableCharByte2BooleanTable(CharByte2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static CharByte2BooleanTable of() {
        return EMPTY;
    }

    public static CharByte2BooleanTable copyOf(CharByte2BooleanTable source) {
        if (source instanceof ImmutableCharByte2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharByte2BooleanHashTable copy = new CharByte2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharByte2BooleanTable(copy);
    }

    public static CharByte2BooleanTable wrap(CharByte2BooleanTable target) {
        if (target instanceof ImmutableCharByte2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharByte2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(char row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(char row, byte column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(char row, byte column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(char row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(char row, byte column, CharByteToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharByteBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharByte2BooleanTableCursor cursor() {
        CharByte2BooleanTableCursor cursor = delegate.cursor();
        return new CharByte2BooleanTableCursor() {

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
            public char row() {
                return cursor.row();
            }

            @Override
            public byte column() {
                return cursor.column();
            }

            @Override
            public boolean value() {
                return cursor.value();
            }

            @Override
            public void value(boolean value) {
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
