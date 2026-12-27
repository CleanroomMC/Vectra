/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharLongLongConsumer;
import com.cleanroommc.vectra.api.function.CharLongToLongFunction;
import com.cleanroommc.vectra.api.table.chars.CharLong2LongTable;
import com.cleanroommc.vectra.api.table.chars.CharLong2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharLong2LongHashTable;

public final class ImmutableCharLong2LongTable implements CharLong2LongTable, Immutable {

    private static final CharLong2LongTable EMPTY = new ImmutableCharLong2LongTable(new CharLong2LongHashTable());

    private final CharLong2LongTable delegate;

    private ImmutableCharLong2LongTable(CharLong2LongTable delegate) {
        this.delegate = delegate;
    }

    public static CharLong2LongTable of() {
        return EMPTY;
    }

    public static CharLong2LongTable copyOf(CharLong2LongTable source) {
        if (source instanceof ImmutableCharLong2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharLong2LongHashTable copy = new CharLong2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharLong2LongTable(copy);
    }

    public static CharLong2LongTable wrap(CharLong2LongTable target) {
        if (target instanceof ImmutableCharLong2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharLong2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(char row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(char row, long column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(char row, long column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(char row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(char row, long column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(char row, long column, CharLongToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharLongLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharLong2LongTableCursor cursor() {
        CharLong2LongTableCursor cursor = delegate.cursor();
        return new CharLong2LongTableCursor() {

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
            public long column() {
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
