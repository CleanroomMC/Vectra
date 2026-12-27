/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharCharIntConsumer;
import com.cleanroommc.vectra.api.function.CharCharToIntFunction;
import com.cleanroommc.vectra.api.table.chars.CharChar2IntTable;
import com.cleanroommc.vectra.api.table.chars.CharChar2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharChar2IntHashTable;

public final class ImmutableCharChar2IntTable implements CharChar2IntTable, Immutable {

    private static final CharChar2IntTable EMPTY = new ImmutableCharChar2IntTable(new CharChar2IntHashTable());

    private final CharChar2IntTable delegate;

    private ImmutableCharChar2IntTable(CharChar2IntTable delegate) {
        this.delegate = delegate;
    }

    public static CharChar2IntTable of() {
        return EMPTY;
    }

    public static CharChar2IntTable copyOf(CharChar2IntTable source) {
        if (source instanceof ImmutableCharChar2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharChar2IntHashTable copy = new CharChar2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharChar2IntTable(copy);
    }

    public static CharChar2IntTable wrap(CharChar2IntTable target) {
        if (target instanceof ImmutableCharChar2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharChar2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(char row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(char row, char column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(char row, char column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(char row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(char row, char column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(char row, char column, CharCharToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharCharIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharChar2IntTableCursor cursor() {
        CharChar2IntTableCursor cursor = delegate.cursor();
        return new CharChar2IntTableCursor() {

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
