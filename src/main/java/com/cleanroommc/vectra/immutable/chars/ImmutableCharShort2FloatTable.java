/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharShortFloatConsumer;
import com.cleanroommc.vectra.api.function.CharShortToFloatFunction;
import com.cleanroommc.vectra.api.table.chars.CharShort2FloatTable;
import com.cleanroommc.vectra.api.table.chars.CharShort2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharShort2FloatHashTable;

public final class ImmutableCharShort2FloatTable implements CharShort2FloatTable, Immutable {

    private static final CharShort2FloatTable EMPTY = new ImmutableCharShort2FloatTable(new CharShort2FloatHashTable());

    private final CharShort2FloatTable delegate;

    private ImmutableCharShort2FloatTable(CharShort2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static CharShort2FloatTable of() {
        return EMPTY;
    }

    public static CharShort2FloatTable copyOf(CharShort2FloatTable source) {
        if (source instanceof ImmutableCharShort2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharShort2FloatHashTable copy = new CharShort2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharShort2FloatTable(copy);
    }

    public static CharShort2FloatTable wrap(CharShort2FloatTable target) {
        if (target instanceof ImmutableCharShort2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharShort2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(char row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(char row, short column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(char row, short column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(char row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(char row, short column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(char row, short column, CharShortToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharShortFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharShort2FloatTableCursor cursor() {
        CharShort2FloatTableCursor cursor = delegate.cursor();
        return new CharShort2FloatTableCursor() {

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
