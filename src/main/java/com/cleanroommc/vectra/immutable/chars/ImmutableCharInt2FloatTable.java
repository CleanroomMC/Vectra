/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharIntFloatConsumer;
import com.cleanroommc.vectra.api.function.CharIntToFloatFunction;
import com.cleanroommc.vectra.api.table.chars.CharInt2FloatTable;
import com.cleanroommc.vectra.api.table.chars.CharInt2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharInt2FloatHashTable;

public final class ImmutableCharInt2FloatTable implements CharInt2FloatTable, Immutable {

    private static final CharInt2FloatTable EMPTY = new ImmutableCharInt2FloatTable(new CharInt2FloatHashTable());

    private final CharInt2FloatTable delegate;

    private ImmutableCharInt2FloatTable(CharInt2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static CharInt2FloatTable of() {
        return EMPTY;
    }

    public static CharInt2FloatTable copyOf(CharInt2FloatTable source) {
        if (source instanceof ImmutableCharInt2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharInt2FloatHashTable copy = new CharInt2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharInt2FloatTable(copy);
    }

    public static CharInt2FloatTable wrap(CharInt2FloatTable target) {
        if (target instanceof ImmutableCharInt2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharInt2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(char row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(char row, int column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(char row, int column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(char row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(char row, int column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(char row, int column, CharIntToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharIntFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharInt2FloatTableCursor cursor() {
        CharInt2FloatTableCursor cursor = delegate.cursor();
        return new CharInt2FloatTableCursor() {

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
