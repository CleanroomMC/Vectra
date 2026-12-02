/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.table.ints;

import com.cleanroommc.vectra.api.function.IntIntDoubleConsumer;
import com.cleanroommc.vectra.api.function.IntIntToDoubleFunction;
import com.cleanroommc.vectra.api.table.ints.IntInt2DoubleTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2DoubleTableCursor;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;

import java.util.Arrays;
import java.util.NoSuchElementException;

/**
 * {@link IntInt2DoubleTable} backed by one open addressing hash table with linear probing. The row and column of a cell are
 * packed into one {@code long} key, so a lookup reads a single key array. Cell (0, 0) lives in a side slot past the
 * table, so {@code 0} can mark an empty slot.
 *
 * <p>Modifying the table other than through the active cursor while iterating is undefined.
 */
public final class IntInt2DoubleHashTable implements IntInt2DoubleTable {

    private long[] cells;
    private double[] values;
    private int size;
    private boolean containsZero;

    /**
     * Creates an empty table.
     */
    public IntInt2DoubleHashTable() {
        allocate(Linear.DEFAULT_CAPACITY);
    }

    /**
     * Creates an empty table that holds {@code expectedSize} cells before it resizes.
     *
     * <p>An {@code expectedSize} of 0 defers allocation to the first insertion.
     *
     * @param expectedSize the number of cells to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public IntInt2DoubleHashTable(int expectedSize) {
        int capacity = Linear.capacityFor(expectedSize);
        if (expectedSize > 0) {
            allocate(capacity);
        } else {
            cells = SharedArrays.LONGS_2;
            values = SharedArrays.DOUBLES_2;
        }
    }

    private static long cell(int row, int column) {
        return (long) row << 32 | (column & 0xFFFFFFFFL);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public double get(int row, int column) {
        int slot = find(cell(row, column));
        return slot < 0 ? 0 : values[slot];
    }

    @Override
    public double getOrDefault(int row, int column, double fallback) {
        int slot = find(cell(row, column));
        return slot < 0 ? fallback : values[slot];
    }

    @Override
    public boolean contains(int row, int column) {
        return find(cell(row, column)) >= 0;
    }

    @Override
    public double put(int row, int column, double value) {
        long cell = cell(row, column);
        int slot = locate(cell);
        if (slot >= 0) {
            double old = values[slot];
            values[slot] = value;
            return old;
        }
        insert(~slot, cell, value);
        return 0;
    }

    @Override
    public double remove(int row, int column) {
        int slot = find(cell(row, column));
        if (slot < 0) {
            return 0;
        }
        double old = values[slot];
        eraseAt(slot);
        return old;
    }

    @Override
    public double addAndGet(int row, int column, double delta) {
        long cell = cell(row, column);
        int slot = locate(cell);
        if (slot >= 0) {
            return values[slot] += delta;
        }
        insert(~slot, cell, delta);
        return delta;
    }

    @Override
    public double computeIfAbsent(int row, int column, IntIntToDoubleFunction mapping) {
        long cell = cell(row, column);
        int slot = locate(cell);
        if (slot >= 0) {
            return values[slot];
        }
        double value = mapping.applyAsDouble(row, column);
        insert(~locate(cell), cell, value);
        return value;
    }

    @Override
    public void forEach(IntIntDoubleConsumer action) {
        long[] cells = this.cells;
        int capacity = cells.length - 1;
        if (containsZero) {
            action.accept(0, 0, values[capacity]);
        }
        for (int i = capacity - 1; i >= 0; i--) {
            long c = cells[i];
            if (c != 0) {
                action.accept((int) (c >>> 32), (int) c, values[i]);
            }
        }
    }

    @Override
    public IntInt2DoubleTableCursor cursor() {
        return new Cursor();
    }

    @Override
    public void clear() {
        if (size != 0) {
            Arrays.fill(cells, 0);
            size = 0;
            containsZero = false;
        }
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

    private void allocate(int capacity) {
        cells = new long[capacity + 1];
        values = new double[capacity + 1];
    }

    private int find(long cell) {
        long[] cells = this.cells;
        int mask = cells.length - 2;
        if (cell == 0) {
            return containsZero ? mask + 1 : -1;
        }
        for (int i = Hashing.mix(cell) & mask;; i = (i + 1) & mask) {
            long c = cells[i];
            if (c == cell) {
                return i;
            }
            if (c == 0) {
                return -1;
            }
        }
    }

    /**
     * Returns the slot holding the cell, or the complement of the slot to insert it into.
     */
    private int locate(long cell) {
        long[] cells = this.cells;
        int mask = cells.length - 2;
        if (cell == 0) {
            return containsZero ? mask + 1 : ~(mask + 1);
        }
        for (int i = Hashing.mix(cell) & mask;; i = (i + 1) & mask) {
            long c = cells[i];
            if (c == cell) {
                return i;
            }
            if (c == 0) {
                return ~i;
            }
        }
    }

    private void insert(int slot, long cell, double value) {
        if (cells == SharedArrays.LONGS_2) {
            allocate(Linear.DEFAULT_CAPACITY);
            slot = ~locate(cell);
        }
        if (cell == 0) {
            containsZero = true;
        }
        cells[slot] = cell;
        values[slot] = value;
        if (++size > Linear.maxFill(cells.length - 1)) {
            rehash((cells.length - 1) << 1);
        }
    }

    private void rehash(int capacity) {
        long[] oldCells = cells;
        double[] oldValues = values;
        int oldCapacity = oldCells.length - 1;
        allocate(capacity);
        long[] cells = this.cells;
        int mask = capacity - 1;
        for (int j = 0; j < oldCapacity; j++) {
            long c = oldCells[j];
            if (c != 0) {
                int i = Hashing.mix(c) & mask;
                while (cells[i] != 0) {
                    i = (i + 1) & mask;
                }
                cells[i] = c;
                values[i] = oldValues[j];
            }
        }
        values[capacity] = oldValues[oldCapacity];
    }

    private void eraseAt(int slot) {
        size--;
        if (slot == cells.length - 1) {
            containsZero = false;
        } else {
            shift(slot, null);
        }
    }

    /**
     * Closes the gap at {@code pos} by moving later cells of the same cluster back. Cells that wrap from the start
     * of the table to its end are reported to {@code wrapped} when it is not {@code null}.
     */
    private void shift(int pos, Cursor wrapped) {
        long[] cells = this.cells;
        double[] values = this.values;
        int mask = cells.length - 2;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            long c;
            for (;;) {
                if ((c = cells[pos]) == 0) {
                    cells[last] = 0;
                    return;
                }
                if (Linear.canShift(last, pos, Hashing.mix(c) & mask)) {
                    break;
                }
                pos = (pos + 1) & mask;
            }
            if (wrapped != null && pos < last) {
                wrapped.addWrapped(c);
            }
            cells[last] = c;
            values[last] = values[pos];
        }
    }

    /**
     * Walks slots from the side slot downward. Backward shift only moves cells toward slots this order has already
     * visited, except for cells that wrap from the start of the table to its end. Removal collects those so they are
     * visited last, by key.
     */
    private final class Cursor implements IntInt2DoubleTableCursor {

        private static final int NONE = -1;
        private static final int WRAPPED = -2;

        private int pos = cells.length - 1;
        private int remaining = size;
        private boolean zeroPending = containsZero;
        private int current = NONE;
        private long[] wrapped;
        private int wrappedCount;
        private long wrappedCell;

        @Override
        public boolean hasNext() {
            return remaining != 0;
        }

        @Override
        public void next() {
            if (remaining == 0) {
                throw new NoSuchElementException();
            }
            remaining--;
            if (zeroPending) {
                zeroPending = false;
                current = cells.length - 1;
                return;
            }
            long[] cells = IntInt2DoubleHashTable.this.cells;
            while (--pos >= 0) {
                if (cells[pos] != 0) {
                    current = pos;
                    return;
                }
            }
            current = WRAPPED;
            wrappedCell = wrapped[--wrappedCount];
        }

        @Override
        public int row() {
            return switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> (int) (wrappedCell >>> 32);
                default -> (int) (cells[current] >>> 32);
            };
        }

        @Override
        public int column() {
            return switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> (int) wrappedCell;
                default -> (int) cells[current];
            };
        }

        @Override
        public double value() {
            return switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> get(row(), column());
                default -> values[current];
            };
        }

        @Override
        public void value(double value) {
            switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> put(row(), column(), value);
                default -> values[current] = value;
            }
        }

        @Override
        public void remove() {
            switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> IntInt2DoubleHashTable.this.remove(row(), column());
                default -> {
                    if (current == cells.length - 1) {
                        eraseAt(current);
                    } else {
                        size--;
                        shift(current, this);
                    }
                }
            }
            current = NONE;
        }

        void addWrapped(long cell) {
            if (wrapped == null) {
                wrapped = new long[2];
            } else if (wrappedCount == wrapped.length) {
                wrapped = Arrays.copyOf(wrapped, wrappedCount << 1);
            }
            wrapped[wrappedCount++] = cell;
        }

    }

}
