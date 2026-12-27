/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharFloatDoubleConsumer;
import com.cleanroommc.vectra.api.function.CharFloatToDoubleFunction;
import com.cleanroommc.vectra.api.table.chars.CharFloat2DoubleTable;
import com.cleanroommc.vectra.api.table.chars.CharFloat2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharFloat2DoubleHashTable;

public final class ImmutableCharFloat2DoubleTable implements CharFloat2DoubleTable, Immutable {

    private static final CharFloat2DoubleTable EMPTY = new ImmutableCharFloat2DoubleTable(new CharFloat2DoubleHashTable());

    private final CharFloat2DoubleTable delegate;

    private ImmutableCharFloat2DoubleTable(CharFloat2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static CharFloat2DoubleTable of() {
        return EMPTY;
    }

    public static CharFloat2DoubleTable copyOf(CharFloat2DoubleTable source) {
        if (source instanceof ImmutableCharFloat2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharFloat2DoubleHashTable copy = new CharFloat2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharFloat2DoubleTable(copy);
    }

    public static CharFloat2DoubleTable wrap(CharFloat2DoubleTable target) {
        if (target instanceof ImmutableCharFloat2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharFloat2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(char row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(char row, float column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(char row, float column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(char row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(char row, float column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(char row, float column, CharFloatToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharFloatDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharFloat2DoubleTableCursor cursor() {
        CharFloat2DoubleTableCursor cursor = delegate.cursor();
        return new CharFloat2DoubleTableCursor() {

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
