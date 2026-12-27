/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharShortLongConsumer;
import com.cleanroommc.vectra.api.function.CharShortToLongFunction;
import com.cleanroommc.vectra.api.table.chars.CharShort2LongTable;
import com.cleanroommc.vectra.api.table.chars.CharShort2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharShort2LongHashTable;

public final class ImmutableCharShort2LongTable implements CharShort2LongTable, Immutable {

    private static final CharShort2LongTable EMPTY = new ImmutableCharShort2LongTable(new CharShort2LongHashTable());

    private final CharShort2LongTable delegate;

    private ImmutableCharShort2LongTable(CharShort2LongTable delegate) {
        this.delegate = delegate;
    }

    public static CharShort2LongTable of() {
        return EMPTY;
    }

    public static CharShort2LongTable copyOf(CharShort2LongTable source) {
        if (source instanceof ImmutableCharShort2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharShort2LongHashTable copy = new CharShort2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharShort2LongTable(copy);
    }

    public static CharShort2LongTable wrap(CharShort2LongTable target) {
        if (target instanceof ImmutableCharShort2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharShort2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(char row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(char row, short column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(char row, short column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(char row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(char row, short column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(char row, short column, CharShortToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharShortLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharShort2LongTableCursor cursor() {
        CharShort2LongTableCursor cursor = delegate.cursor();
        return new CharShort2LongTableCursor() {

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
            public short column() {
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
