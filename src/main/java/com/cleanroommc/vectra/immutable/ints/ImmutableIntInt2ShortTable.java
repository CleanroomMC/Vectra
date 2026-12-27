/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntIntShortConsumer;
import com.cleanroommc.vectra.api.function.IntIntToShortFunction;
import com.cleanroommc.vectra.api.table.ints.IntInt2ShortTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.table.ints.IntInt2ShortHashTable;

import java.util.IntSummaryStatistics;
import java.util.NoSuchElementException;

public final class ImmutableIntInt2ShortTable implements IntInt2ShortTable, Immutable {

    private static final IntInt2ShortTable EMPTY = new ImmutableIntInt2ShortTable(new IntInt2ShortHashTable());

    private final IntInt2ShortTable delegate;
    private final IntGrid grid;
    private final short[] values;

    private ImmutableIntInt2ShortTable(IntInt2ShortTable delegate) {
        this.delegate = delegate;
        grid = null;
        values = null;
    }

    private ImmutableIntInt2ShortTable(IntInt2ShortTable source, IntGrid grid) {
        delegate = null;
        this.grid = grid;
        values = new short[grid.area];
        source.forEach((r, c, v) -> {
            int i = grid.index(r, c);
            values[i] = v;
            grid.mark(i);
        });
    }

    public static IntInt2ShortTable of() {
        return EMPTY;
    }

    public static IntInt2ShortTable copyOf(IntInt2ShortTable source) {
        if (source instanceof ImmutableIntInt2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return freeze(source, true);
    }

    public static IntInt2ShortTable wrap(IntInt2ShortTable target) {
        if (target instanceof ImmutableIntInt2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : freeze(target, false);
    }

    private static IntInt2ShortTable freeze(IntInt2ShortTable source, boolean copy) {
        if (source.size() >= 16 && source instanceof IntInt2ShortHashTable) {
            IntSummaryStatistics rows = new IntSummaryStatistics();
            IntSummaryStatistics columns = new IntSummaryStatistics();
            source.forEach((r, c, _) -> {
                rows.accept(r);
                columns.accept(c);
            });
            IntGrid grid = IntGrid.create(source.size(), rows, columns);
            if (grid != null) {
                return new ImmutableIntInt2ShortTable(source, grid);
            }
        }
        if (!copy) {
            return new ImmutableIntInt2ShortTable(source);
        }
        IntInt2ShortHashTable snapshot = new IntInt2ShortHashTable(source.size());
        source.forEach(snapshot::put);
        return new ImmutableIntInt2ShortTable(snapshot);
    }

    @Override
    public int size() {
        return grid == null ? delegate.size() : grid.size;
    }

    @Override
    public short get(int row, int column) {
        if (grid == null) {
            return delegate.get(row, column);
        }
        int i = grid.index(row, column);
        return i < 0 ? 0 : values[i];
    }

    @Override
    public short getOrDefault(int row, int column, short fallback) {
        if (grid == null) {
            return delegate.getOrDefault(row, column, fallback);
        }
        int i = grid.index(row, column);
        return grid.contains(i) ? values[i] : fallback;
    }

    @Override
    public boolean contains(int row, int column) {
        if (grid == null) {
            return delegate.contains(row, column);
        }
        int i = grid.index(row, column);
        return grid.contains(i);
    }

    @Override
    public short put(int row, int column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(int row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(int row, int column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(int row, int column, IntIntToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntIntShortConsumer action) {
        if (grid == null) {
            delegate.forEach(action);
            return;
        }
        for (int i = grid.next(0); i >= 0; i = grid.next(i + 1)) {
            action.accept(grid.row(i), grid.column(i), values[i]);
        }
    }

    @Override
    public IntInt2ShortTableCursor cursor() {
        IntInt2ShortTableCursor cursor = grid == null ? delegate.cursor() : null;
        return new IntInt2ShortTableCursor() {

            private int current = -1;
            private int next = grid == null ? -1 : grid.next(0);

            @Override
            public boolean hasNext() {
                return grid == null ? cursor.hasNext() : next >= 0;
            }

            @Override
            public void next() {
                if (grid == null) {
                    cursor.next();
                    return;
                }
                if (next < 0) {
                    throw new NoSuchElementException();
                }
                current = next;
                next = grid.next(current + 1);
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

            @Override
            public int row() {
                return grid == null ? cursor.row() : grid.row(index());
            }

            @Override
            public int column() {
                return grid == null ? cursor.column() : grid.column(index());
            }

            @Override
            public short value() {
                return grid == null ? cursor.value() : values[index()];
            }

            @Override
            public void value(short value) {
                throw new UnsupportedOperationException();
            }

            private int index() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return current;
            }

        };
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean equals(Object o) {
        return Contracts.equals(this, o);
    }

    @Override
    public int hashCode() {
        return Contracts.hashCode(this);
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

}
