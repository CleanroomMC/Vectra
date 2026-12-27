/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharLongBooleanConsumer;
import com.cleanroommc.vectra.api.function.CharLongToBooleanFunction;
import com.cleanroommc.vectra.api.table.chars.CharLong2BooleanTable;
import com.cleanroommc.vectra.api.table.chars.CharLong2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharLong2BooleanHashTable;

public final class ImmutableCharLong2BooleanTable implements CharLong2BooleanTable, Immutable {

    private static final CharLong2BooleanTable EMPTY = new ImmutableCharLong2BooleanTable(new CharLong2BooleanHashTable());

    private final CharLong2BooleanTable delegate;

    private ImmutableCharLong2BooleanTable(CharLong2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static CharLong2BooleanTable of() {
        return EMPTY;
    }

    public static CharLong2BooleanTable copyOf(CharLong2BooleanTable source) {
        if (source instanceof ImmutableCharLong2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharLong2BooleanHashTable copy = new CharLong2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharLong2BooleanTable(copy);
    }

    public static CharLong2BooleanTable wrap(CharLong2BooleanTable target) {
        if (target instanceof ImmutableCharLong2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharLong2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(char row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(char row, long column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(char row, long column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(char row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(char row, long column, CharLongToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharLongBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharLong2BooleanTableCursor cursor() {
        CharLong2BooleanTableCursor cursor = delegate.cursor();
        return new CharLong2BooleanTableCursor() {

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
