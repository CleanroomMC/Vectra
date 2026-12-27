/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharShortDoubleConsumer;
import com.cleanroommc.vectra.api.function.CharShortToDoubleFunction;
import com.cleanroommc.vectra.api.table.chars.CharShort2DoubleTable;
import com.cleanroommc.vectra.api.table.chars.CharShort2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharShort2DoubleHashTable;

public final class ImmutableCharShort2DoubleTable implements CharShort2DoubleTable, Immutable {

    private static final CharShort2DoubleTable EMPTY = new ImmutableCharShort2DoubleTable(new CharShort2DoubleHashTable());

    private final CharShort2DoubleTable delegate;

    private ImmutableCharShort2DoubleTable(CharShort2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static CharShort2DoubleTable of() {
        return EMPTY;
    }

    public static CharShort2DoubleTable copyOf(CharShort2DoubleTable source) {
        if (source instanceof ImmutableCharShort2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharShort2DoubleHashTable copy = new CharShort2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharShort2DoubleTable(copy);
    }

    public static CharShort2DoubleTable wrap(CharShort2DoubleTable target) {
        if (target instanceof ImmutableCharShort2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharShort2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(char row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(char row, short column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(char row, short column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(char row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(char row, short column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(char row, short column, CharShortToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharShortDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharShort2DoubleTableCursor cursor() {
        CharShort2DoubleTableCursor cursor = delegate.cursor();
        return new CharShort2DoubleTableCursor() {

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
