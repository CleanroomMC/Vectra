/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntIntCharConsumer;
import com.cleanroommc.vectra.api.function.IntIntToCharFunction;
import com.cleanroommc.vectra.api.table.ints.IntInt2CharTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.table.ints.IntInt2CharHashTable;

import java.util.IntSummaryStatistics;
import java.util.NoSuchElementException;

public final class ImmutableIntInt2CharTable implements IntInt2CharTable, Immutable {

    private static final IntInt2CharTable EMPTY = new ImmutableIntInt2CharTable(new IntInt2CharHashTable());

    private final IntInt2CharTable delegate;
    private final IntGrid grid;
    private final char[] values;

    private ImmutableIntInt2CharTable(IntInt2CharTable delegate) {
        this.delegate = delegate;
        grid = null;
        values = null;
    }

    private ImmutableIntInt2CharTable(IntInt2CharTable source, IntGrid grid) {
        delegate = null;
        this.grid = grid;
        values = new char[grid.area];
        source.forEach((r, c, v) -> {
            int i = grid.index(r, c);
            values[i] = v;
            grid.mark(i);
        });
    }

    public static IntInt2CharTable of() {
        return EMPTY;
    }

    public static IntInt2CharTable copyOf(IntInt2CharTable source) {
        if (source instanceof ImmutableIntInt2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return freeze(source, true);
    }

    public static IntInt2CharTable wrap(IntInt2CharTable target) {
        if (target instanceof ImmutableIntInt2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : freeze(target, false);
    }

    private static IntInt2CharTable freeze(IntInt2CharTable source, boolean copy) {
        if (source.size() >= 16 && source instanceof IntInt2CharHashTable) {
            IntSummaryStatistics rows = new IntSummaryStatistics();
            IntSummaryStatistics columns = new IntSummaryStatistics();
            source.forEach((r, c, _) -> {
                rows.accept(r);
                columns.accept(c);
            });
            IntGrid grid = IntGrid.create(source.size(), rows, columns);
            if (grid != null) {
                return new ImmutableIntInt2CharTable(source, grid);
            }
        }
        if (!copy) {
            return new ImmutableIntInt2CharTable(source);
        }
        IntInt2CharHashTable snapshot = new IntInt2CharHashTable(source.size());
        source.forEach(snapshot::put);
        return new ImmutableIntInt2CharTable(snapshot);
    }

    @Override
    public int size() {
        return grid == null ? delegate.size() : grid.size;
    }

    @Override
    public char get(int row, int column) {
        if (grid == null) {
            return delegate.get(row, column);
        }
        int i = grid.index(row, column);
        return i < 0 ? 0 : values[i];
    }

    @Override
    public char getOrDefault(int row, int column, char fallback) {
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
    public char put(int row, int column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(int row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(int row, int column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(int row, int column, IntIntToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntIntCharConsumer action) {
        if (grid == null) {
            delegate.forEach(action);
            return;
        }
        for (int i = grid.next(0); i >= 0; i = grid.next(i + 1)) {
            action.accept(grid.row(i), grid.column(i), values[i]);
        }
    }

    @Override
    public IntInt2CharTableCursor cursor() {
        IntInt2CharTableCursor cursor = grid == null ? delegate.cursor() : null;
        return new IntInt2CharTableCursor() {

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
            public char value() {
                return grid == null ? cursor.value() : values[index()];
            }

            @Override
            public void value(char value) {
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
