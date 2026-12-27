/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortDoubleCharConsumer;
import com.cleanroommc.vectra.api.function.ShortDoubleToCharFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortDouble2CharTable;
import com.cleanroommc.vectra.api.table.shorts.ShortDouble2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortDouble2CharHashTable;

public final class ImmutableShortDouble2CharTable implements ShortDouble2CharTable, Immutable {

    private static final ShortDouble2CharTable EMPTY = new ImmutableShortDouble2CharTable(new ShortDouble2CharHashTable());

    private final ShortDouble2CharTable delegate;

    private ImmutableShortDouble2CharTable(ShortDouble2CharTable delegate) {
        this.delegate = delegate;
    }

    public static ShortDouble2CharTable of() {
        return EMPTY;
    }

    public static ShortDouble2CharTable copyOf(ShortDouble2CharTable source) {
        if (source instanceof ImmutableShortDouble2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortDouble2CharHashTable copy = new ShortDouble2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortDouble2CharTable(copy);
    }

    public static ShortDouble2CharTable wrap(ShortDouble2CharTable target) {
        if (target instanceof ImmutableShortDouble2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortDouble2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(short row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(short row, double column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(short row, double column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(short row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(short row, double column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(short row, double column, ShortDoubleToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortDoubleCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortDouble2CharTableCursor cursor() {
        ShortDouble2CharTableCursor cursor = delegate.cursor();
        return new ShortDouble2CharTableCursor() {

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
            public short row() {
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
