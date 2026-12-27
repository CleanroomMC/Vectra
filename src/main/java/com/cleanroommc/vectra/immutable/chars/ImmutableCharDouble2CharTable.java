/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharDoubleCharConsumer;
import com.cleanroommc.vectra.api.function.CharDoubleToCharFunction;
import com.cleanroommc.vectra.api.table.chars.CharDouble2CharTable;
import com.cleanroommc.vectra.api.table.chars.CharDouble2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharDouble2CharHashTable;

public final class ImmutableCharDouble2CharTable implements CharDouble2CharTable, Immutable {

    private static final CharDouble2CharTable EMPTY = new ImmutableCharDouble2CharTable(new CharDouble2CharHashTable());

    private final CharDouble2CharTable delegate;

    private ImmutableCharDouble2CharTable(CharDouble2CharTable delegate) {
        this.delegate = delegate;
    }

    public static CharDouble2CharTable of() {
        return EMPTY;
    }

    public static CharDouble2CharTable copyOf(CharDouble2CharTable source) {
        if (source instanceof ImmutableCharDouble2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharDouble2CharHashTable copy = new CharDouble2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharDouble2CharTable(copy);
    }

    public static CharDouble2CharTable wrap(CharDouble2CharTable target) {
        if (target instanceof ImmutableCharDouble2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharDouble2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(char row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(char row, double column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(char row, double column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(char row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(char row, double column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(char row, double column, CharDoubleToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharDoubleCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharDouble2CharTableCursor cursor() {
        CharDouble2CharTableCursor cursor = delegate.cursor();
        return new CharDouble2CharTableCursor() {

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
            public char value() {
                return cursor.value();
            }

            @Override
            public void value(char value) {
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
