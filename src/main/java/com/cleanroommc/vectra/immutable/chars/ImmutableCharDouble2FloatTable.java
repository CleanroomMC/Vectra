/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharDoubleFloatConsumer;
import com.cleanroommc.vectra.api.function.CharDoubleToFloatFunction;
import com.cleanroommc.vectra.api.table.chars.CharDouble2FloatTable;
import com.cleanroommc.vectra.api.table.chars.CharDouble2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharDouble2FloatHashTable;

public final class ImmutableCharDouble2FloatTable implements CharDouble2FloatTable, Immutable {

    private static final CharDouble2FloatTable EMPTY = new ImmutableCharDouble2FloatTable(new CharDouble2FloatHashTable());

    private final CharDouble2FloatTable delegate;

    private ImmutableCharDouble2FloatTable(CharDouble2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static CharDouble2FloatTable of() {
        return EMPTY;
    }

    public static CharDouble2FloatTable copyOf(CharDouble2FloatTable source) {
        if (source instanceof ImmutableCharDouble2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharDouble2FloatHashTable copy = new CharDouble2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharDouble2FloatTable(copy);
    }

    public static CharDouble2FloatTable wrap(CharDouble2FloatTable target) {
        if (target instanceof ImmutableCharDouble2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharDouble2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(char row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(char row, double column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(char row, double column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(char row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(char row, double column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(char row, double column, CharDoubleToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharDoubleFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharDouble2FloatTableCursor cursor() {
        CharDouble2FloatTableCursor cursor = delegate.cursor();
        return new CharDouble2FloatTableCursor() {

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
            public float value() {
                return cursor.value();
            }

            @Override
            public void value(float value) {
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
