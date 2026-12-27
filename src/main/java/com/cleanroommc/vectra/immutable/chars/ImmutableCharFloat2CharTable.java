/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharFloatCharConsumer;
import com.cleanroommc.vectra.api.function.CharFloatToCharFunction;
import com.cleanroommc.vectra.api.table.chars.CharFloat2CharTable;
import com.cleanroommc.vectra.api.table.chars.CharFloat2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharFloat2CharHashTable;

public final class ImmutableCharFloat2CharTable implements CharFloat2CharTable, Immutable {

    private static final CharFloat2CharTable EMPTY = new ImmutableCharFloat2CharTable(new CharFloat2CharHashTable());

    private final CharFloat2CharTable delegate;

    private ImmutableCharFloat2CharTable(CharFloat2CharTable delegate) {
        this.delegate = delegate;
    }

    public static CharFloat2CharTable of() {
        return EMPTY;
    }

    public static CharFloat2CharTable copyOf(CharFloat2CharTable source) {
        if (source instanceof ImmutableCharFloat2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharFloat2CharHashTable copy = new CharFloat2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharFloat2CharTable(copy);
    }

    public static CharFloat2CharTable wrap(CharFloat2CharTable target) {
        if (target instanceof ImmutableCharFloat2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharFloat2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(char row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(char row, float column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(char row, float column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(char row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(char row, float column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(char row, float column, CharFloatToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharFloatCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharFloat2CharTableCursor cursor() {
        CharFloat2CharTableCursor cursor = delegate.cursor();
        return new CharFloat2CharTableCursor() {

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
            public float column() {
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
