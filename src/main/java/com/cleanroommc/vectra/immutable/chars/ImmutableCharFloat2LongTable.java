/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharFloatLongConsumer;
import com.cleanroommc.vectra.api.function.CharFloatToLongFunction;
import com.cleanroommc.vectra.api.table.chars.CharFloat2LongTable;
import com.cleanroommc.vectra.api.table.chars.CharFloat2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharFloat2LongHashTable;

public final class ImmutableCharFloat2LongTable implements CharFloat2LongTable, Immutable {

    private static final CharFloat2LongTable EMPTY = new ImmutableCharFloat2LongTable(new CharFloat2LongHashTable());

    private final CharFloat2LongTable delegate;

    private ImmutableCharFloat2LongTable(CharFloat2LongTable delegate) {
        this.delegate = delegate;
    }

    public static CharFloat2LongTable of() {
        return EMPTY;
    }

    public static CharFloat2LongTable copyOf(CharFloat2LongTable source) {
        if (source instanceof ImmutableCharFloat2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharFloat2LongHashTable copy = new CharFloat2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharFloat2LongTable(copy);
    }

    public static CharFloat2LongTable wrap(CharFloat2LongTable target) {
        if (target instanceof ImmutableCharFloat2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharFloat2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(char row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(char row, float column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(char row, float column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(char row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(char row, float column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(char row, float column, CharFloatToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharFloatLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharFloat2LongTableCursor cursor() {
        CharFloat2LongTableCursor cursor = delegate.cursor();
        return new CharFloat2LongTableCursor() {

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
            public float column() {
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
