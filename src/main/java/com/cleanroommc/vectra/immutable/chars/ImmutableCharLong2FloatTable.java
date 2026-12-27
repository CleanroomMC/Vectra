/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharLongFloatConsumer;
import com.cleanroommc.vectra.api.function.CharLongToFloatFunction;
import com.cleanroommc.vectra.api.table.chars.CharLong2FloatTable;
import com.cleanroommc.vectra.api.table.chars.CharLong2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharLong2FloatHashTable;

public final class ImmutableCharLong2FloatTable implements CharLong2FloatTable, Immutable {

    private static final CharLong2FloatTable EMPTY = new ImmutableCharLong2FloatTable(new CharLong2FloatHashTable());

    private final CharLong2FloatTable delegate;

    private ImmutableCharLong2FloatTable(CharLong2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static CharLong2FloatTable of() {
        return EMPTY;
    }

    public static CharLong2FloatTable copyOf(CharLong2FloatTable source) {
        if (source instanceof ImmutableCharLong2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharLong2FloatHashTable copy = new CharLong2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharLong2FloatTable(copy);
    }

    public static CharLong2FloatTable wrap(CharLong2FloatTable target) {
        if (target instanceof ImmutableCharLong2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharLong2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(char row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(char row, long column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(char row, long column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(char row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(char row, long column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(char row, long column, CharLongToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharLongFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharLong2FloatTableCursor cursor() {
        CharLong2FloatTableCursor cursor = delegate.cursor();
        return new CharLong2FloatTableCursor() {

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
