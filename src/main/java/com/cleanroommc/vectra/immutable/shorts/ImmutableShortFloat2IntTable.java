/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortFloatIntConsumer;
import com.cleanroommc.vectra.api.function.ShortFloatToIntFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortFloat2IntTable;
import com.cleanroommc.vectra.api.table.shorts.ShortFloat2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortFloat2IntHashTable;

public final class ImmutableShortFloat2IntTable implements ShortFloat2IntTable, Immutable {

    private static final ShortFloat2IntTable EMPTY = new ImmutableShortFloat2IntTable(new ShortFloat2IntHashTable());

    private final ShortFloat2IntTable delegate;

    private ImmutableShortFloat2IntTable(ShortFloat2IntTable delegate) {
        this.delegate = delegate;
    }

    public static ShortFloat2IntTable of() {
        return EMPTY;
    }

    public static ShortFloat2IntTable copyOf(ShortFloat2IntTable source) {
        if (source instanceof ImmutableShortFloat2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortFloat2IntHashTable copy = new ShortFloat2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortFloat2IntTable(copy);
    }

    public static ShortFloat2IntTable wrap(ShortFloat2IntTable target) {
        if (target instanceof ImmutableShortFloat2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortFloat2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(short row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(short row, float column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(short row, float column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(short row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(short row, float column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(short row, float column, ShortFloatToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortFloatIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortFloat2IntTableCursor cursor() {
        ShortFloat2IntTableCursor cursor = delegate.cursor();
        return new ShortFloat2IntTableCursor() {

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
