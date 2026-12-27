/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharIntIntConsumer;
import com.cleanroommc.vectra.api.function.CharIntToIntFunction;
import com.cleanroommc.vectra.api.table.chars.CharInt2IntTable;
import com.cleanroommc.vectra.api.table.chars.CharInt2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharInt2IntHashTable;

public final class ImmutableCharInt2IntTable implements CharInt2IntTable, Immutable {

    private static final CharInt2IntTable EMPTY = new ImmutableCharInt2IntTable(new CharInt2IntHashTable());

    private final CharInt2IntTable delegate;

    private ImmutableCharInt2IntTable(CharInt2IntTable delegate) {
        this.delegate = delegate;
    }

    public static CharInt2IntTable of() {
        return EMPTY;
    }

    public static CharInt2IntTable copyOf(CharInt2IntTable source) {
        if (source instanceof ImmutableCharInt2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharInt2IntHashTable copy = new CharInt2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharInt2IntTable(copy);
    }

    public static CharInt2IntTable wrap(CharInt2IntTable target) {
        if (target instanceof ImmutableCharInt2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharInt2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(char row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(char row, int column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(char row, int column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(char row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(char row, int column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(char row, int column, CharIntToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharIntIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharInt2IntTableCursor cursor() {
        CharInt2IntTableCursor cursor = delegate.cursor();
        return new CharInt2IntTableCursor() {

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
            public int value() {
                return cursor.value();
            }

            @Override
            public void value(int value) {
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
