/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortFloatCharConsumer;
import com.cleanroommc.vectra.api.function.ShortFloatToCharFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortFloat2CharTable;
import com.cleanroommc.vectra.api.table.shorts.ShortFloat2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortFloat2CharHashTable;

public final class ImmutableShortFloat2CharTable implements ShortFloat2CharTable, Immutable {

    private static final ShortFloat2CharTable EMPTY = new ImmutableShortFloat2CharTable(new ShortFloat2CharHashTable());

    private final ShortFloat2CharTable delegate;

    private ImmutableShortFloat2CharTable(ShortFloat2CharTable delegate) {
        this.delegate = delegate;
    }

    public static ShortFloat2CharTable of() {
        return EMPTY;
    }

    public static ShortFloat2CharTable copyOf(ShortFloat2CharTable source) {
        if (source instanceof ImmutableShortFloat2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortFloat2CharHashTable copy = new ShortFloat2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortFloat2CharTable(copy);
    }

    public static ShortFloat2CharTable wrap(ShortFloat2CharTable target) {
        if (target instanceof ImmutableShortFloat2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortFloat2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(short row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(short row, float column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(short row, float column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(short row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(short row, float column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(short row, float column, ShortFloatToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortFloatCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortFloat2CharTableCursor cursor() {
        ShortFloat2CharTableCursor cursor = delegate.cursor();
        return new ShortFloat2CharTableCursor() {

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
