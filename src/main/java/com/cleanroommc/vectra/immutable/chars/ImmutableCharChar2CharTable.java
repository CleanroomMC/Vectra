/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharCharCharConsumer;
import com.cleanroommc.vectra.api.table.chars.CharChar2CharTable;
import com.cleanroommc.vectra.api.table.chars.CharChar2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharChar2CharHashTable;

public final class ImmutableCharChar2CharTable implements CharChar2CharTable, Immutable {

    private static final CharChar2CharTable EMPTY = new ImmutableCharChar2CharTable(new CharChar2CharHashTable());

    private final CharChar2CharTable delegate;

    private ImmutableCharChar2CharTable(CharChar2CharTable delegate) {
        this.delegate = delegate;
    }

    public static CharChar2CharTable of() {
        return EMPTY;
    }

    public static CharChar2CharTable copyOf(CharChar2CharTable source) {
        if (source instanceof ImmutableCharChar2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharChar2CharHashTable copy = new CharChar2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharChar2CharTable(copy);
    }

    public static CharChar2CharTable wrap(CharChar2CharTable target) {
        if (target instanceof ImmutableCharChar2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharChar2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(char row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(char row, char column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(char row, char column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(char row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(char row, char column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(char row, char column, CharBinaryOperator mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharCharCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharChar2CharTableCursor cursor() {
        CharChar2CharTableCursor cursor = delegate.cursor();
        return new CharChar2CharTableCursor() {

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
