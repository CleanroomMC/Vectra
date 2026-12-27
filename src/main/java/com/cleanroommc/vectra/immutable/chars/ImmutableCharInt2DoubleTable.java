/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharIntDoubleConsumer;
import com.cleanroommc.vectra.api.function.CharIntToDoubleFunction;
import com.cleanroommc.vectra.api.table.chars.CharInt2DoubleTable;
import com.cleanroommc.vectra.api.table.chars.CharInt2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharInt2DoubleHashTable;

public final class ImmutableCharInt2DoubleTable implements CharInt2DoubleTable, Immutable {

    private static final CharInt2DoubleTable EMPTY = new ImmutableCharInt2DoubleTable(new CharInt2DoubleHashTable());

    private final CharInt2DoubleTable delegate;

    private ImmutableCharInt2DoubleTable(CharInt2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static CharInt2DoubleTable of() {
        return EMPTY;
    }

    public static CharInt2DoubleTable copyOf(CharInt2DoubleTable source) {
        if (source instanceof ImmutableCharInt2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharInt2DoubleHashTable copy = new CharInt2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharInt2DoubleTable(copy);
    }

    public static CharInt2DoubleTable wrap(CharInt2DoubleTable target) {
        if (target instanceof ImmutableCharInt2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharInt2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(char row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(char row, int column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(char row, int column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(char row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(char row, int column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(char row, int column, CharIntToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharIntDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharInt2DoubleTableCursor cursor() {
        CharInt2DoubleTableCursor cursor = delegate.cursor();
        return new CharInt2DoubleTableCursor() {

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
