/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharCharFloatConsumer;
import com.cleanroommc.vectra.api.function.CharCharToFloatFunction;
import com.cleanroommc.vectra.api.table.chars.CharChar2FloatTable;
import com.cleanroommc.vectra.api.table.chars.CharChar2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharChar2FloatHashTable;

public final class ImmutableCharChar2FloatTable implements CharChar2FloatTable, Immutable {

    private static final CharChar2FloatTable EMPTY = new ImmutableCharChar2FloatTable(new CharChar2FloatHashTable());

    private final CharChar2FloatTable delegate;

    private ImmutableCharChar2FloatTable(CharChar2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static CharChar2FloatTable of() {
        return EMPTY;
    }

    public static CharChar2FloatTable copyOf(CharChar2FloatTable source) {
        if (source instanceof ImmutableCharChar2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharChar2FloatHashTable copy = new CharChar2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharChar2FloatTable(copy);
    }

    public static CharChar2FloatTable wrap(CharChar2FloatTable target) {
        if (target instanceof ImmutableCharChar2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharChar2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(char row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(char row, char column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(char row, char column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(char row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(char row, char column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(char row, char column, CharCharToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharCharFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharChar2FloatTableCursor cursor() {
        CharChar2FloatTableCursor cursor = delegate.cursor();
        return new CharChar2FloatTableCursor() {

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
