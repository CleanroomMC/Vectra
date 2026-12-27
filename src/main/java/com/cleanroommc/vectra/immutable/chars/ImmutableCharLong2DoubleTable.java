/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharLongDoubleConsumer;
import com.cleanroommc.vectra.api.function.CharLongToDoubleFunction;
import com.cleanroommc.vectra.api.table.chars.CharLong2DoubleTable;
import com.cleanroommc.vectra.api.table.chars.CharLong2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharLong2DoubleHashTable;

public final class ImmutableCharLong2DoubleTable implements CharLong2DoubleTable, Immutable {

    private static final CharLong2DoubleTable EMPTY = new ImmutableCharLong2DoubleTable(new CharLong2DoubleHashTable());

    private final CharLong2DoubleTable delegate;

    private ImmutableCharLong2DoubleTable(CharLong2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static CharLong2DoubleTable of() {
        return EMPTY;
    }

    public static CharLong2DoubleTable copyOf(CharLong2DoubleTable source) {
        if (source instanceof ImmutableCharLong2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharLong2DoubleHashTable copy = new CharLong2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharLong2DoubleTable(copy);
    }

    public static CharLong2DoubleTable wrap(CharLong2DoubleTable target) {
        if (target instanceof ImmutableCharLong2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharLong2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(char row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(char row, long column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(char row, long column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(char row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(char row, long column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(char row, long column, CharLongToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharLongDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharLong2DoubleTableCursor cursor() {
        CharLong2DoubleTableCursor cursor = delegate.cursor();
        return new CharLong2DoubleTableCursor() {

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
            public double value() {
                return cursor.value();
            }

            @Override
            public void value(double value) {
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
