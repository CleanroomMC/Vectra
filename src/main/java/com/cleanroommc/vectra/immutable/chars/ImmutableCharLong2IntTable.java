/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharLongIntConsumer;
import com.cleanroommc.vectra.api.function.CharLongToIntFunction;
import com.cleanroommc.vectra.api.table.chars.CharLong2IntTable;
import com.cleanroommc.vectra.api.table.chars.CharLong2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharLong2IntHashTable;

public final class ImmutableCharLong2IntTable implements CharLong2IntTable, Immutable {

    private static final CharLong2IntTable EMPTY = new ImmutableCharLong2IntTable(new CharLong2IntHashTable());

    private final CharLong2IntTable delegate;

    private ImmutableCharLong2IntTable(CharLong2IntTable delegate) {
        this.delegate = delegate;
    }

    public static CharLong2IntTable of() {
        return EMPTY;
    }

    public static CharLong2IntTable copyOf(CharLong2IntTable source) {
        if (source instanceof ImmutableCharLong2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharLong2IntHashTable copy = new CharLong2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharLong2IntTable(copy);
    }

    public static CharLong2IntTable wrap(CharLong2IntTable target) {
        if (target instanceof ImmutableCharLong2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharLong2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(char row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(char row, long column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(char row, long column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(char row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(char row, long column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(char row, long column, CharLongToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharLongIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharLong2IntTableCursor cursor() {
        CharLong2IntTableCursor cursor = delegate.cursor();
        return new CharLong2IntTableCursor() {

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
