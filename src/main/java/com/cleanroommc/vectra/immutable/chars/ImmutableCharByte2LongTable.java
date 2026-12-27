/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharByteLongConsumer;
import com.cleanroommc.vectra.api.function.CharByteToLongFunction;
import com.cleanroommc.vectra.api.table.chars.CharByte2LongTable;
import com.cleanroommc.vectra.api.table.chars.CharByte2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharByte2LongHashTable;

public final class ImmutableCharByte2LongTable implements CharByte2LongTable, Immutable {

    private static final CharByte2LongTable EMPTY = new ImmutableCharByte2LongTable(new CharByte2LongHashTable());

    private final CharByte2LongTable delegate;

    private ImmutableCharByte2LongTable(CharByte2LongTable delegate) {
        this.delegate = delegate;
    }

    public static CharByte2LongTable of() {
        return EMPTY;
    }

    public static CharByte2LongTable copyOf(CharByte2LongTable source) {
        if (source instanceof ImmutableCharByte2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharByte2LongHashTable copy = new CharByte2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharByte2LongTable(copy);
    }

    public static CharByte2LongTable wrap(CharByte2LongTable target) {
        if (target instanceof ImmutableCharByte2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharByte2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(char row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(char row, byte column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(char row, byte column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(char row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(char row, byte column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(char row, byte column, CharByteToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharByteLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharByte2LongTableCursor cursor() {
        CharByte2LongTableCursor cursor = delegate.cursor();
        return new CharByte2LongTableCursor() {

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
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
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
