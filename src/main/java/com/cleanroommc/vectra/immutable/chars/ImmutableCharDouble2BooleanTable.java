/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharDoubleBooleanConsumer;
import com.cleanroommc.vectra.api.function.CharDoubleToBooleanFunction;
import com.cleanroommc.vectra.api.table.chars.CharDouble2BooleanTable;
import com.cleanroommc.vectra.api.table.chars.CharDouble2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharDouble2BooleanHashTable;

public final class ImmutableCharDouble2BooleanTable implements CharDouble2BooleanTable, Immutable {

    private static final CharDouble2BooleanTable EMPTY = new ImmutableCharDouble2BooleanTable(new CharDouble2BooleanHashTable());

    private final CharDouble2BooleanTable delegate;

    private ImmutableCharDouble2BooleanTable(CharDouble2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static CharDouble2BooleanTable of() {
        return EMPTY;
    }

    public static CharDouble2BooleanTable copyOf(CharDouble2BooleanTable source) {
        if (source instanceof ImmutableCharDouble2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharDouble2BooleanHashTable copy = new CharDouble2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharDouble2BooleanTable(copy);
    }

    public static CharDouble2BooleanTable wrap(CharDouble2BooleanTable target) {
        if (target instanceof ImmutableCharDouble2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharDouble2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(char row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(char row, double column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(char row, double column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(char row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(char row, double column, CharDoubleToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharDoubleBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharDouble2BooleanTableCursor cursor() {
        CharDouble2BooleanTableCursor cursor = delegate.cursor();
        return new CharDouble2BooleanTableCursor() {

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
