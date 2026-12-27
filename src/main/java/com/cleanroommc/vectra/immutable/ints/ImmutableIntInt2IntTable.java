/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntIntIntConsumer;
import com.cleanroommc.vectra.api.table.ints.IntInt2IntTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.table.ints.IntInt2IntHashTable;

import java.util.IntSummaryStatistics;
import java.util.NoSuchElementException;
import java.util.function.IntBinaryOperator;

public final class ImmutableIntInt2IntTable implements IntInt2IntTable, Immutable {

    private static final IntInt2IntTable EMPTY = new ImmutableIntInt2IntTable(new IntInt2IntHashTable());

    private final IntInt2IntTable delegate;
    private final IntGrid grid;
    private final int[] values;

    private ImmutableIntInt2IntTable(IntInt2IntTable delegate) {
        this.delegate = delegate;
        grid = null;
        values = null;
    }

    private ImmutableIntInt2IntTable(IntInt2IntTable source, IntGrid grid) {
        delegate = null;
        this.grid = grid;
        values = new int[grid.area];
        source.forEach((r, c, v) -> {
            int i = grid.index(r, c);
            values[i] = v;
            grid.mark(i);
        });
    }

    public static IntInt2IntTable of() {
        return EMPTY;
    }

    public static IntInt2IntTable copyOf(IntInt2IntTable source) {
        if (source instanceof ImmutableIntInt2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return freeze(source, true);
    }

    public static IntInt2IntTable wrap(IntInt2IntTable target) {
        if (target instanceof ImmutableIntInt2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : freeze(target, false);
    }

    private static IntInt2IntTable freeze(IntInt2IntTable source, boolean copy) {
        if (source.size() >= 16 && source instanceof IntInt2IntHashTable) {
            IntSummaryStatistics rows = new IntSummaryStatistics();
            IntSummaryStatistics columns = new IntSummaryStatistics();
            source.forEach((r, c, _) -> {
                rows.accept(r);
                columns.accept(c);
            });
            IntGrid grid = IntGrid.create(source.size(), rows, columns);
            if (grid != null) {
                return new ImmutableIntInt2IntTable(source, grid);
            }
        }
        if (!copy) {
            return new ImmutableIntInt2IntTable(source);
        }
        IntInt2IntHashTable snapshot = new IntInt2IntHashTable(source.size());
        source.forEach(snapshot::put);
        return new ImmutableIntInt2IntTable(snapshot);
    }

    @Override
    public int size() {
        return grid == null ? delegate.size() : grid.size;
    }

    @Override
    public int get(int row, int column) {
        if (grid == null) {
            return delegate.get(row, column);
        }
        int i = grid.index(row, column);
        return i < 0 ? 0 : values[i];
    }

    @Override
    public int getOrDefault(int row, int column, int fallback) {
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
    public int put(int row, int column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(int row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(int row, int column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(int row, int column, IntBinaryOperator mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntIntIntConsumer action) {
        if (grid == null) {
            delegate.forEach(action);
            return;
        }
        for (int i = grid.next(0); i >= 0; i = grid.next(i + 1)) {
            action.accept(grid.row(i), grid.column(i), values[i]);
        }
    }

    @Override
    public IntInt2IntTableCursor cursor() {
        IntInt2IntTableCursor cursor = grid == null ? delegate.cursor() : null;
        return new IntInt2IntTableCursor() {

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
            public int value() {
                return grid == null ? cursor.value() : values[index()];
            }

            @Override
            public void value(int value) {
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
