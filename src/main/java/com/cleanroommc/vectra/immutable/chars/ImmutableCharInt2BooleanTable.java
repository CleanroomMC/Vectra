/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharIntBooleanConsumer;
import com.cleanroommc.vectra.api.function.CharIntToBooleanFunction;
import com.cleanroommc.vectra.api.table.chars.CharInt2BooleanTable;
import com.cleanroommc.vectra.api.table.chars.CharInt2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharInt2BooleanHashTable;

public final class ImmutableCharInt2BooleanTable implements CharInt2BooleanTable, Immutable {

    private static final CharInt2BooleanTable EMPTY = new ImmutableCharInt2BooleanTable(new CharInt2BooleanHashTable());

    private final CharInt2BooleanTable delegate;

    private ImmutableCharInt2BooleanTable(CharInt2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static CharInt2BooleanTable of() {
        return EMPTY;
    }

    public static CharInt2BooleanTable copyOf(CharInt2BooleanTable source) {
        if (source instanceof ImmutableCharInt2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharInt2BooleanHashTable copy = new CharInt2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharInt2BooleanTable(copy);
    }

    public static CharInt2BooleanTable wrap(CharInt2BooleanTable target) {
        if (target instanceof ImmutableCharInt2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharInt2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(char row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(char row, int column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(char row, int column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(char row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(char row, int column, CharIntToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharIntBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharInt2BooleanTableCursor cursor() {
        CharInt2BooleanTableCursor cursor = delegate.cursor();
        return new CharInt2BooleanTableCursor() {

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
            public boolean value() {
                return cursor.value();
            }

            @Override
            public void value(boolean value) {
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
