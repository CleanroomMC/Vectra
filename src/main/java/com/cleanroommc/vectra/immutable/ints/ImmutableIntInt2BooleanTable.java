/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntIntBooleanConsumer;
import com.cleanroommc.vectra.api.function.IntIntToBooleanFunction;
import com.cleanroommc.vectra.api.table.ints.IntInt2BooleanTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.table.ints.IntInt2BooleanHashTable;

import java.util.IntSummaryStatistics;
import java.util.NoSuchElementException;

public final class ImmutableIntInt2BooleanTable implements IntInt2BooleanTable, Immutable {

    private static final IntInt2BooleanTable EMPTY = new ImmutableIntInt2BooleanTable(new IntInt2BooleanHashTable());

    private final IntInt2BooleanTable delegate;
    private final IntGrid grid;
    private final long[] values;

    private ImmutableIntInt2BooleanTable(IntInt2BooleanTable delegate) {
        this.delegate = delegate;
        grid = null;
        values = null;
    }

    private ImmutableIntInt2BooleanTable(IntInt2BooleanTable source, IntGrid grid) {
        delegate = null;
        this.grid = grid;
        values = new long[Bits.words(grid.area)];
        source.forEach((r, c, v) -> {
            int i = grid.index(r, c);
            Bits.set(values, i, v);
            grid.mark(i);
        });
    }

    public static IntInt2BooleanTable of() {
        return EMPTY;
    }

    public static IntInt2BooleanTable copyOf(IntInt2BooleanTable source) {
        if (source instanceof ImmutableIntInt2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return freeze(source, true);
    }

    public static IntInt2BooleanTable wrap(IntInt2BooleanTable target) {
        if (target instanceof ImmutableIntInt2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : freeze(target, false);
    }

    private static IntInt2BooleanTable freeze(IntInt2BooleanTable source, boolean copy) {
        if (source.size() >= 16 && source instanceof IntInt2BooleanHashTable) {
            IntSummaryStatistics rows = new IntSummaryStatistics();
            IntSummaryStatistics columns = new IntSummaryStatistics();
            source.forEach((r, c, _) -> {
                rows.accept(r);
                columns.accept(c);
            });
            IntGrid grid = IntGrid.create(source.size(), rows, columns);
            if (grid != null) {
                return new ImmutableIntInt2BooleanTable(source, grid);
            }
        }
        if (!copy) {
            return new ImmutableIntInt2BooleanTable(source);
        }
        IntInt2BooleanHashTable snapshot = new IntInt2BooleanHashTable(source.size());
        source.forEach(snapshot::put);
        return new ImmutableIntInt2BooleanTable(snapshot);
    }

    @Override
    public int size() {
        return grid == null ? delegate.size() : grid.size;
    }

    @Override
    public boolean get(int row, int column) {
        if (grid == null) {
            return delegate.get(row, column);
        }
        int i = grid.index(row, column);
        return i < 0 ? false : Bits.get(values, i);
    }

    @Override
    public boolean getOrDefault(int row, int column, boolean fallback) {
        if (grid == null) {
            return delegate.getOrDefault(row, column, fallback);
        }
        int i = grid.index(row, column);
        return grid.contains(i) ? Bits.get(values, i) : fallback;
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
    public boolean put(int row, int column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(int row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(int row, int column, IntIntToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntIntBooleanConsumer action) {
        if (grid == null) {
            delegate.forEach(action);
            return;
        }
        for (int i = grid.next(0); i >= 0; i = grid.next(i + 1)) {
            action.accept(grid.row(i), grid.column(i), Bits.get(values, i));
        }
    }

    @Override
    public IntInt2BooleanTableCursor cursor() {
        IntInt2BooleanTableCursor cursor = grid == null ? delegate.cursor() : null;
        return new IntInt2BooleanTableCursor() {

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
            public boolean value() {
                return grid == null ? cursor.value() : Bits.get(values, index());
            }

            @Override
            public void value(boolean value) {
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
