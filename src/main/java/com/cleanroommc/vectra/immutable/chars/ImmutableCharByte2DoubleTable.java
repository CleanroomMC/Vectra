/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharByteDoubleConsumer;
import com.cleanroommc.vectra.api.function.CharByteToDoubleFunction;
import com.cleanroommc.vectra.api.table.chars.CharByte2DoubleTable;
import com.cleanroommc.vectra.api.table.chars.CharByte2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharByte2DoubleHashTable;

public final class ImmutableCharByte2DoubleTable implements CharByte2DoubleTable, Immutable {

    private static final CharByte2DoubleTable EMPTY = new ImmutableCharByte2DoubleTable(new CharByte2DoubleHashTable());

    private final CharByte2DoubleTable delegate;

    private ImmutableCharByte2DoubleTable(CharByte2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static CharByte2DoubleTable of() {
        return EMPTY;
    }

    public static CharByte2DoubleTable copyOf(CharByte2DoubleTable source) {
        if (source instanceof ImmutableCharByte2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharByte2DoubleHashTable copy = new CharByte2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharByte2DoubleTable(copy);
    }

    public static CharByte2DoubleTable wrap(CharByte2DoubleTable target) {
        if (target instanceof ImmutableCharByte2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharByte2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(char row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(char row, byte column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(char row, byte column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(char row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(char row, byte column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(char row, byte column, CharByteToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharByteDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharByte2DoubleTableCursor cursor() {
        CharByte2DoubleTableCursor cursor = delegate.cursor();
        return new CharByte2DoubleTableCursor() {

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
            public byte column() {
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
