/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharShortBooleanConsumer;
import com.cleanroommc.vectra.api.function.CharShortToBooleanFunction;
import com.cleanroommc.vectra.api.table.chars.CharShort2BooleanTable;
import com.cleanroommc.vectra.api.table.chars.CharShort2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharShort2BooleanHashTable;

public final class ImmutableCharShort2BooleanTable implements CharShort2BooleanTable, Immutable {

    private static final CharShort2BooleanTable EMPTY = new ImmutableCharShort2BooleanTable(new CharShort2BooleanHashTable());

    private final CharShort2BooleanTable delegate;

    private ImmutableCharShort2BooleanTable(CharShort2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static CharShort2BooleanTable of() {
        return EMPTY;
    }

    public static CharShort2BooleanTable copyOf(CharShort2BooleanTable source) {
        if (source instanceof ImmutableCharShort2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharShort2BooleanHashTable copy = new CharShort2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharShort2BooleanTable(copy);
    }

    public static CharShort2BooleanTable wrap(CharShort2BooleanTable target) {
        if (target instanceof ImmutableCharShort2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharShort2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(char row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(char row, short column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(char row, short column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(char row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(char row, short column, CharShortToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharShortBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharShort2BooleanTableCursor cursor() {
        CharShort2BooleanTableCursor cursor = delegate.cursor();
        return new CharShort2BooleanTableCursor() {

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
