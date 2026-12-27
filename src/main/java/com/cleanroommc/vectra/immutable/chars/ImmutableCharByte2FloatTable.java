/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharByteFloatConsumer;
import com.cleanroommc.vectra.api.function.CharByteToFloatFunction;
import com.cleanroommc.vectra.api.table.chars.CharByte2FloatTable;
import com.cleanroommc.vectra.api.table.chars.CharByte2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharByte2FloatHashTable;

public final class ImmutableCharByte2FloatTable implements CharByte2FloatTable, Immutable {

    private static final CharByte2FloatTable EMPTY = new ImmutableCharByte2FloatTable(new CharByte2FloatHashTable());

    private final CharByte2FloatTable delegate;

    private ImmutableCharByte2FloatTable(CharByte2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static CharByte2FloatTable of() {
        return EMPTY;
    }

    public static CharByte2FloatTable copyOf(CharByte2FloatTable source) {
        if (source instanceof ImmutableCharByte2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharByte2FloatHashTable copy = new CharByte2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharByte2FloatTable(copy);
    }

    public static CharByte2FloatTable wrap(CharByte2FloatTable target) {
        if (target instanceof ImmutableCharByte2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharByte2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(char row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(char row, byte column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(char row, byte column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(char row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(char row, byte column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(char row, byte column, CharByteToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharByteFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharByte2FloatTableCursor cursor() {
        CharByte2FloatTableCursor cursor = delegate.cursor();
        return new CharByte2FloatTableCursor() {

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
