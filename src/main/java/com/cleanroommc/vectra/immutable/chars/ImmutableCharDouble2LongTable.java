/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharDoubleLongConsumer;
import com.cleanroommc.vectra.api.function.CharDoubleToLongFunction;
import com.cleanroommc.vectra.api.table.chars.CharDouble2LongTable;
import com.cleanroommc.vectra.api.table.chars.CharDouble2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharDouble2LongHashTable;

public final class ImmutableCharDouble2LongTable implements CharDouble2LongTable, Immutable {

    private static final CharDouble2LongTable EMPTY = new ImmutableCharDouble2LongTable(new CharDouble2LongHashTable());

    private final CharDouble2LongTable delegate;

    private ImmutableCharDouble2LongTable(CharDouble2LongTable delegate) {
        this.delegate = delegate;
    }

    public static CharDouble2LongTable of() {
        return EMPTY;
    }

    public static CharDouble2LongTable copyOf(CharDouble2LongTable source) {
        if (source instanceof ImmutableCharDouble2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharDouble2LongHashTable copy = new CharDouble2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharDouble2LongTable(copy);
    }

    public static CharDouble2LongTable wrap(CharDouble2LongTable target) {
        if (target instanceof ImmutableCharDouble2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharDouble2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(char row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(char row, double column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(char row, double column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(char row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(char row, double column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(char row, double column, CharDoubleToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharDoubleLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharDouble2LongTableCursor cursor() {
        CharDouble2LongTableCursor cursor = delegate.cursor();
        return new CharDouble2LongTableCursor() {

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
            public double column() {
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
