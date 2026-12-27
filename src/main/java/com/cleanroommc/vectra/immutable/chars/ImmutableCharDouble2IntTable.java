/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharDoubleIntConsumer;
import com.cleanroommc.vectra.api.function.CharDoubleToIntFunction;
import com.cleanroommc.vectra.api.table.chars.CharDouble2IntTable;
import com.cleanroommc.vectra.api.table.chars.CharDouble2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharDouble2IntHashTable;

public final class ImmutableCharDouble2IntTable implements CharDouble2IntTable, Immutable {

    private static final CharDouble2IntTable EMPTY = new ImmutableCharDouble2IntTable(new CharDouble2IntHashTable());

    private final CharDouble2IntTable delegate;

    private ImmutableCharDouble2IntTable(CharDouble2IntTable delegate) {
        this.delegate = delegate;
    }

    public static CharDouble2IntTable of() {
        return EMPTY;
    }

    public static CharDouble2IntTable copyOf(CharDouble2IntTable source) {
        if (source instanceof ImmutableCharDouble2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharDouble2IntHashTable copy = new CharDouble2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharDouble2IntTable(copy);
    }

    public static CharDouble2IntTable wrap(CharDouble2IntTable target) {
        if (target instanceof ImmutableCharDouble2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharDouble2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(char row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(char row, double column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(char row, double column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(char row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(char row, double column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(char row, double column, CharDoubleToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharDoubleIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharDouble2IntTableCursor cursor() {
        CharDouble2IntTableCursor cursor = delegate.cursor();
        return new CharDouble2IntTableCursor() {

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
