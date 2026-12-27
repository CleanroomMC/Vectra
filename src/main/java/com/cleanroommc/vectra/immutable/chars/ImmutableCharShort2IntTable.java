/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharShortIntConsumer;
import com.cleanroommc.vectra.api.function.CharShortToIntFunction;
import com.cleanroommc.vectra.api.table.chars.CharShort2IntTable;
import com.cleanroommc.vectra.api.table.chars.CharShort2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharShort2IntHashTable;

public final class ImmutableCharShort2IntTable implements CharShort2IntTable, Immutable {

    private static final CharShort2IntTable EMPTY = new ImmutableCharShort2IntTable(new CharShort2IntHashTable());

    private final CharShort2IntTable delegate;

    private ImmutableCharShort2IntTable(CharShort2IntTable delegate) {
        this.delegate = delegate;
    }

    public static CharShort2IntTable of() {
        return EMPTY;
    }

    public static CharShort2IntTable copyOf(CharShort2IntTable source) {
        if (source instanceof ImmutableCharShort2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharShort2IntHashTable copy = new CharShort2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharShort2IntTable(copy);
    }

    public static CharShort2IntTable wrap(CharShort2IntTable target) {
        if (target instanceof ImmutableCharShort2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharShort2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(char row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(char row, short column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(char row, short column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(char row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(char row, short column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(char row, short column, CharShortToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharShortIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharShort2IntTableCursor cursor() {
        CharShort2IntTableCursor cursor = delegate.cursor();
        return new CharShort2IntTableCursor() {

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
