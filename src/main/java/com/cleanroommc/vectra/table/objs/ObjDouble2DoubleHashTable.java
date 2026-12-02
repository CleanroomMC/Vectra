/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.table.objs;

import com.cleanroommc.vectra.api.function.ObjDoubleDoubleConsumer;
import com.cleanroommc.vectra.api.function.ObjDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.table.objs.ObjDouble2DoubleTable;
import com.cleanroommc.vectra.api.table.objs.ObjDouble2DoubleTableCursor;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;

import java.util.Arrays;
import java.util.NoSuchElementException;

/**
 * {@link ObjDouble2DoubleTable} backed by one open addressing hash table with linear probing. Rows, columns, cached hashes and
 * values sit in parallel arrays, so a lookup compares the cached hash before it touches either key.
 *
 * <p>Modifying the table other than through the active cursor while iterating is undefined.
 *
 * @param <R> the row type
 */
@SuppressWarnings("unchecked")
public final class ObjDouble2DoubleHashTable<R> implements ObjDouble2DoubleTable<R> {

    private Object[] rows;
    private double[] columns;
    private int[] hashes;
    private double[] values;
    private int size;

    /**
     * Creates an empty table.
     */
    public ObjDouble2DoubleHashTable() {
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
    public ObjDouble2DoubleHashTable(int expectedSize) {
        int capacity = Linear.capacityFor(expectedSize);
        if (expectedSize > 0) {
            allocate(capacity);
        } else {
            rows = SharedArrays.OBJS_1;
            columns = SharedArrays.DOUBLES_1;
            hashes = SharedArrays.INTS_1;
            values = SharedArrays.DOUBLES_1;
        }
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public double get(R row, double column) {
        int slot = find(row, column, Hashing.tag(row.hashCode(), Double.hashCode(column)));
        return slot < 0 ? 0 : values[slot];
    }

    @Override
    public double getOrDefault(R row, double column, double fallback) {
        int slot = find(row, column, Hashing.tag(row.hashCode(), Double.hashCode(column)));
        return slot < 0 ? fallback : values[slot];
    }

    @Override
    public boolean contains(R row, double column) {
        return find(row, column, Hashing.tag(row.hashCode(), Double.hashCode(column))) >= 0;
    }

    @Override
    public double put(R row, double column, double value) {
        int hash = Hashing.tag(row.hashCode(), Double.hashCode(column));
        int slot = locate(row, column, hash);
        if (slot >= 0) {
            double old = values[slot];
            values[slot] = value;
            return old;
        }
        insert(~slot, hash, row, column, value);
        return 0;
    }

    @Override
    public double remove(R row, double column) {
        int slot = find(row, column, Hashing.tag(row.hashCode(), Double.hashCode(column)));
        if (slot < 0) {
            return 0;
        }
        double old = values[slot];
        size--;
        shift(slot, null);
        return old;
    }

    @Override
    public double addAndGet(R row, double column, double delta) {
        int hash = Hashing.tag(row.hashCode(), Double.hashCode(column));
        int slot = locate(row, column, hash);
        if (slot >= 0) {
            return values[slot] += delta;
        }
        insert(~slot, hash, row, column, delta);
        return delta;
    }

    @Override
    public double computeIfAbsent(R row, double column, ObjDoubleToDoubleFunction<? super R> mapping) {
        int hash = Hashing.tag(row.hashCode(), Double.hashCode(column));
        int slot = locate(row, column, hash);
        if (slot >= 0) {
            return values[slot];
        }
        double value = mapping.applyAsDouble(row, column);
        insert(~locate(row, column, hash), hash, row, column, value);
        return value;
    }

    @Override
    public void forEach(ObjDoubleDoubleConsumer<? super R> action) {
        int[] hashes = this.hashes;
        for (int i = hashes.length - 1; i >= 0; i--) {
            if (hashes[i] != 0) {
                action.accept((R) rows[i], columns[i], values[i]);
            }
        }
    }

    @Override
    public ObjDouble2DoubleTableCursor<R> cursor() {
        return new Cursor();
    }

    @Override
    public void clear() {
        if (size != 0) {
            Arrays.fill(hashes, 0);
            Arrays.fill(rows, null);
            size = 0;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof ObjDouble2DoubleTable<?> t) || t.size() != size) {
            return false;
        }
        ObjDouble2DoubleTable<R> other = (ObjDouble2DoubleTable<R>) t;
        for (ObjDouble2DoubleTableCursor<R> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            R row = cursor.row();
            double column = cursor.column();
            double value = cursor.value();
            if (!(other.contains(row, column)
                    && Double.doubleToLongBits(other.get(row, column)) == Double.doubleToLongBits(value))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        int h = 0;
        int[] hashes = this.hashes;
        for (int i = 0; i < hashes.length; i++) {
            if (hashes[i] != 0) {
                h += (31 * rows[i].hashCode() + Double.hashCode(columns[i])) ^ Double.hashCode(values[i]);
            }
        }
        return h;
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder("{");
        forEach((row, column, value) -> {
            if (out.length() > 1) {
                out.append(", ");
            }
            out.append('(').append(row).append(", ").append(column).append(")=").append(value);
        });
        return out.append('}').toString();
    }

    private void allocate(int capacity) {
        rows = new Object[capacity];
        columns = new double[capacity];
        hashes = new int[capacity];
        values = new double[capacity];
    }

    private int find(R row, double column, int hash) {
        Object[] rows = this.rows;
        double[] columns = this.columns;
        int[] hashes = this.hashes;
        int mask = hashes.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            int h = hashes[i];
            if (h == 0) {
                return -1;
            }
            if (h == hash
                    && row.equals(rows[i])
                    && Double.doubleToLongBits(columns[i]) == Double.doubleToLongBits(column)) {
                return i;
            }
        }
    }

    /**
     * Returns the slot holding the cell, or the complement of the slot to insert it into.
     */
    private int locate(R row, double column, int hash) {
        Object[] rows = this.rows;
        double[] columns = this.columns;
        int[] hashes = this.hashes;
        int mask = hashes.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            int h = hashes[i];
            if (h == 0) {
                return ~i;
            }
            if (h == hash
                    && row.equals(rows[i])
                    && Double.doubleToLongBits(columns[i]) == Double.doubleToLongBits(column)) {
                return i;
            }
        }
    }

    private void insert(int slot, int hash, R row, double column, double value) {
        if (hashes == SharedArrays.INTS_1) {
            allocate(Linear.DEFAULT_CAPACITY);
            slot = ~locate(row, column, hash);
        }
        rows[slot] = row;
        columns[slot] = column;
        hashes[slot] = hash;
        values[slot] = value;
        if (++size > Linear.maxFill(hashes.length)) {
            rehash(hashes.length << 1);
        }
    }

    private void rehash(int capacity) {
        Object[] oldRows = rows;
        double[] oldColumns = columns;
        int[] oldHashes = hashes;
        double[] oldValues = values;
        allocate(capacity);
        int[] hashes = this.hashes;
        int mask = capacity - 1;
        for (int j = 0; j < oldHashes.length; j++) {
            int h = oldHashes[j];
            if (h != 0) {
                int i = h & mask;
                while (hashes[i] != 0) {
                    i = (i + 1) & mask;
                }
                rows[i] = oldRows[j];
                columns[i] = oldColumns[j];
                hashes[i] = h;
                values[i] = oldValues[j];
            }
        }
    }

    /**
     * Closes the gap at {@code pos} by moving later cells of the same cluster back. Cells that wrap from the start
     * of the table to its end are reported to {@code wrapped} when it is not {@code null}.
     */
    private void shift(int pos, Cursor wrapped) {
        Object[] rows = this.rows;
        double[] columns = this.columns;
        int[] hashes = this.hashes;
        double[] values = this.values;
        int mask = hashes.length - 1;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            for (;;) {
                if (hashes[pos] == 0) {
                    hashes[last] = 0;
                    rows[last] = null;
                    return;
                }
                if (Linear.canShift(last, pos, hashes[pos] & mask)) {
                    break;
                }
                pos = (pos + 1) & mask;
            }
            if (wrapped != null && pos < last) {
                wrapped.addWrapped(rows[pos], columns[pos]);
            }
            rows[last] = rows[pos];
            columns[last] = columns[pos];
            hashes[last] = hashes[pos];
            values[last] = values[pos];
        }
    }

    /**
     * Walks slots downward. Backward shift only moves cells toward slots this order has already visited, except for
     * cells that wrap from the start of the table to its end. Removal collects those so they are visited last, by
     * row and column.
     */
    private final class Cursor implements ObjDouble2DoubleTableCursor<R> {

        private static final int NONE = -1;
        private static final int WRAPPED = -2;

        private int pos = hashes.length;
        private int remaining = size;
        private int current = NONE;
        private Object[] wrappedRows;
        private double[] wrappedColumns;
        private int wrappedCount;
        private R wrappedRow;
        private double wrappedColumn;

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
            int[] hashes = ObjDouble2DoubleHashTable.this.hashes;
            while (--pos >= 0) {
                if (hashes[pos] != 0) {
                    current = pos;
                    return;
                }
            }
            current = WRAPPED;
            wrappedCount--;
            wrappedRow = (R) wrappedRows[wrappedCount];
            wrappedColumn = wrappedColumns[wrappedCount];
            wrappedRows[wrappedCount] = null;
        }

        @Override
        public R row() {
            return switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> wrappedRow;
                default -> (R) rows[current];
            };
        }

        @Override
        public double column() {
            return switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> wrappedColumn;
                default -> columns[current];
            };
        }

        @Override
        public double value() {
            return switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> get(wrappedRow, wrappedColumn);
                default -> values[current];
            };
        }

        @Override
        public void value(double value) {
            switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> put(wrappedRow, wrappedColumn, value);
                default -> values[current] = value;
            }
        }

        @Override
        public void remove() {
            switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> ObjDouble2DoubleHashTable.this.remove(wrappedRow, wrappedColumn);
                default -> {
                    size--;
                    shift(current, this);
                }
            }
            current = NONE;
        }

        void addWrapped(Object row, double column) {
            if (wrappedRows == null) {
                wrappedRows = new Object[2];
                wrappedColumns = new double[2];
            } else if (wrappedCount == wrappedRows.length) {
                wrappedRows = Arrays.copyOf(wrappedRows, wrappedCount << 1);
                wrappedColumns = Arrays.copyOf(wrappedColumns, wrappedCount << 1);
            }
            wrappedRows[wrappedCount] = row;
            wrappedColumns[wrappedCount++] = column;
        }

    }

}
