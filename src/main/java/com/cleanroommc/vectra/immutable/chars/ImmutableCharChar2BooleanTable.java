/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharCharBooleanConsumer;
import com.cleanroommc.vectra.api.function.CharCharToBooleanFunction;
import com.cleanroommc.vectra.api.table.chars.CharChar2BooleanTable;
import com.cleanroommc.vectra.api.table.chars.CharChar2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharChar2BooleanHashTable;

public final class ImmutableCharChar2BooleanTable implements CharChar2BooleanTable, Immutable {

    private static final CharChar2BooleanTable EMPTY = new ImmutableCharChar2BooleanTable(new CharChar2BooleanHashTable());

    private final CharChar2BooleanTable delegate;

    private ImmutableCharChar2BooleanTable(CharChar2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static CharChar2BooleanTable of() {
        return EMPTY;
    }

    public static CharChar2BooleanTable copyOf(CharChar2BooleanTable source) {
        if (source instanceof ImmutableCharChar2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharChar2BooleanHashTable copy = new CharChar2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharChar2BooleanTable(copy);
    }

    public static CharChar2BooleanTable wrap(CharChar2BooleanTable target) {
        if (target instanceof ImmutableCharChar2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharChar2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(char row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(char row, char column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(char row, char column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(char row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(char row, char column, CharCharToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharCharBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharChar2BooleanTableCursor cursor() {
        CharChar2BooleanTableCursor cursor = delegate.cursor();
        return new CharChar2BooleanTableCursor() {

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
