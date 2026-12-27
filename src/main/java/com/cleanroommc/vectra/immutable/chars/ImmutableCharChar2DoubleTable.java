/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharCharDoubleConsumer;
import com.cleanroommc.vectra.api.function.CharCharToDoubleFunction;
import com.cleanroommc.vectra.api.table.chars.CharChar2DoubleTable;
import com.cleanroommc.vectra.api.table.chars.CharChar2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharChar2DoubleHashTable;

public final class ImmutableCharChar2DoubleTable implements CharChar2DoubleTable, Immutable {

    private static final CharChar2DoubleTable EMPTY = new ImmutableCharChar2DoubleTable(new CharChar2DoubleHashTable());

    private final CharChar2DoubleTable delegate;

    private ImmutableCharChar2DoubleTable(CharChar2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static CharChar2DoubleTable of() {
        return EMPTY;
    }

    public static CharChar2DoubleTable copyOf(CharChar2DoubleTable source) {
        if (source instanceof ImmutableCharChar2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharChar2DoubleHashTable copy = new CharChar2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharChar2DoubleTable(copy);
    }

    public static CharChar2DoubleTable wrap(CharChar2DoubleTable target) {
        if (target instanceof ImmutableCharChar2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharChar2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(char row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(char row, char column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(char row, char column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(char row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(char row, char column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(char row, char column, CharCharToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharCharDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharChar2DoubleTableCursor cursor() {
        CharChar2DoubleTableCursor cursor = delegate.cursor();
        return new CharChar2DoubleTableCursor() {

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
