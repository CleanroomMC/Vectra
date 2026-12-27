/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharIntLongConsumer;
import com.cleanroommc.vectra.api.function.CharIntToLongFunction;
import com.cleanroommc.vectra.api.table.chars.CharInt2LongTable;
import com.cleanroommc.vectra.api.table.chars.CharInt2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharInt2LongHashTable;

public final class ImmutableCharInt2LongTable implements CharInt2LongTable, Immutable {

    private static final CharInt2LongTable EMPTY = new ImmutableCharInt2LongTable(new CharInt2LongHashTable());

    private final CharInt2LongTable delegate;

    private ImmutableCharInt2LongTable(CharInt2LongTable delegate) {
        this.delegate = delegate;
    }

    public static CharInt2LongTable of() {
        return EMPTY;
    }

    public static CharInt2LongTable copyOf(CharInt2LongTable source) {
        if (source instanceof ImmutableCharInt2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharInt2LongHashTable copy = new CharInt2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharInt2LongTable(copy);
    }

    public static CharInt2LongTable wrap(CharInt2LongTable target) {
        if (target instanceof ImmutableCharInt2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharInt2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(char row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(char row, int column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(char row, int column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(char row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(char row, int column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(char row, int column, CharIntToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharIntLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharInt2LongTableCursor cursor() {
        CharInt2LongTableCursor cursor = delegate.cursor();
        return new CharInt2LongTableCursor() {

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
            public int column() {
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
