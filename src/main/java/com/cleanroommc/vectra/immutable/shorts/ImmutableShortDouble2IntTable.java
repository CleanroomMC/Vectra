/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortDoubleIntConsumer;
import com.cleanroommc.vectra.api.function.ShortDoubleToIntFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortDouble2IntTable;
import com.cleanroommc.vectra.api.table.shorts.ShortDouble2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortDouble2IntHashTable;

public final class ImmutableShortDouble2IntTable implements ShortDouble2IntTable, Immutable {

    private static final ShortDouble2IntTable EMPTY = new ImmutableShortDouble2IntTable(new ShortDouble2IntHashTable());

    private final ShortDouble2IntTable delegate;

    private ImmutableShortDouble2IntTable(ShortDouble2IntTable delegate) {
        this.delegate = delegate;
    }

    public static ShortDouble2IntTable of() {
        return EMPTY;
    }

    public static ShortDouble2IntTable copyOf(ShortDouble2IntTable source) {
        if (source instanceof ImmutableShortDouble2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortDouble2IntHashTable copy = new ShortDouble2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortDouble2IntTable(copy);
    }

    public static ShortDouble2IntTable wrap(ShortDouble2IntTable target) {
        if (target instanceof ImmutableShortDouble2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortDouble2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(short row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(short row, double column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(short row, double column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(short row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(short row, double column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(short row, double column, ShortDoubleToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortDoubleIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortDouble2IntTableCursor cursor() {
        ShortDouble2IntTableCursor cursor = delegate.cursor();
        return new ShortDouble2IntTableCursor() {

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
