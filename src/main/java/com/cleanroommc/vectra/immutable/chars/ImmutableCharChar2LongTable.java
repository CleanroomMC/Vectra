/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharCharLongConsumer;
import com.cleanroommc.vectra.api.function.CharCharToLongFunction;
import com.cleanroommc.vectra.api.table.chars.CharChar2LongTable;
import com.cleanroommc.vectra.api.table.chars.CharChar2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharChar2LongHashTable;

public final class ImmutableCharChar2LongTable implements CharChar2LongTable, Immutable {

    private static final CharChar2LongTable EMPTY = new ImmutableCharChar2LongTable(new CharChar2LongHashTable());

    private final CharChar2LongTable delegate;

    private ImmutableCharChar2LongTable(CharChar2LongTable delegate) {
        this.delegate = delegate;
    }

    public static CharChar2LongTable of() {
        return EMPTY;
    }

    public static CharChar2LongTable copyOf(CharChar2LongTable source) {
        if (source instanceof ImmutableCharChar2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharChar2LongHashTable copy = new CharChar2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharChar2LongTable(copy);
    }

    public static CharChar2LongTable wrap(CharChar2LongTable target) {
        if (target instanceof ImmutableCharChar2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharChar2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(char row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(char row, char column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(char row, char column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(char row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(char row, char column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(char row, char column, CharCharToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharCharLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharChar2LongTableCursor cursor() {
        CharChar2LongTableCursor cursor = delegate.cursor();
        return new CharChar2LongTableCursor() {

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
            public char column() {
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
