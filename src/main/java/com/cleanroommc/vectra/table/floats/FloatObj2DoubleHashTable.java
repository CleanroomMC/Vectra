/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.table.floats;

import com.cleanroommc.vectra.api.function.FloatObjDoubleConsumer;
import com.cleanroommc.vectra.api.function.FloatObjToDoubleFunction;
import com.cleanroommc.vectra.api.table.floats.FloatObj2DoubleTable;
import com.cleanroommc.vectra.api.table.floats.FloatObj2DoubleTableCursor;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;

import java.util.Arrays;
import java.util.NoSuchElementException;

/**
 * {@link FloatObj2DoubleTable} backed by one open addressing hash table with linear probing. Rows, columns, cached hashes and
 * values sit in parallel arrays, so a lookup compares the cached hash before it touches either key.
 *
 * <p>Modifying the table other than through the active cursor while iterating is undefined.
 *
 * @param <C> the column type
 */
@SuppressWarnings("unchecked")
public final class FloatObj2DoubleHashTable<C> implements FloatObj2DoubleTable<C> {

    private float[] rows;
    private Object[] columns;
    private int[] hashes;
    private double[] values;
    private int size;

    /**
     * Creates an empty table.
     */
    public FloatObj2DoubleHashTable() {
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
    public FloatObj2DoubleHashTable(int expectedSize) {
        int capacity = Linear.capacityFor(expectedSize);
        if (expectedSize > 0) {
            allocate(capacity);
        } else {
            rows = SharedArrays.FLOATS_1;
            columns = SharedArrays.OBJS_1;
            hashes = SharedArrays.INTS_1;
            values = SharedArrays.DOUBLES_1;
        }
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public double get(float row, C column) {
        int slot = find(row, column, Hashing.tag(Float.hashCode(row), column.hashCode()));
        return slot < 0 ? 0 : values[slot];
    }

    @Override
    public double getOrDefault(float row, C column, double fallback) {
        int slot = find(row, column, Hashing.tag(Float.hashCode(row), column.hashCode()));
        return slot < 0 ? fallback : values[slot];
    }

    @Override
    public boolean contains(float row, C column) {
        return find(row, column, Hashing.tag(Float.hashCode(row), column.hashCode())) >= 0;
    }

    @Override
    public double put(float row, C column, double value) {
        int hash = Hashing.tag(Float.hashCode(row), column.hashCode());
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
    public double remove(float row, C column) {
        int slot = find(row, column, Hashing.tag(Float.hashCode(row), column.hashCode()));
        if (slot < 0) {
            return 0;
        }
        double old = values[slot];
        size--;
        shift(slot, null);
        return old;
    }

    @Override
    public double addAndGet(float row, C column, double delta) {
        int hash = Hashing.tag(Float.hashCode(row), column.hashCode());
        int slot = locate(row, column, hash);
        if (slot >= 0) {
            return values[slot] += delta;
        }
        insert(~slot, hash, row, column, delta);
        return delta;
    }

    @Override
    public double computeIfAbsent(float row, C column, FloatObjToDoubleFunction<? super C> mapping) {
        int hash = Hashing.tag(Float.hashCode(row), column.hashCode());
        int slot = locate(row, column, hash);
        if (slot >= 0) {
            return values[slot];
        }
        double value = mapping.applyAsDouble(row, column);
        insert(~locate(row, column, hash), hash, row, column, value);
        return value;
    }

    @Override
    public void forEach(FloatObjDoubleConsumer<? super C> action) {
        int[] hashes = this.hashes;
        for (int i = hashes.length - 1; i >= 0; i--) {
            if (hashes[i] != 0) {
                action.accept(rows[i], (C) columns[i], values[i]);
            }
        }
    }

    @Override
    public FloatObj2DoubleTableCursor<C> cursor() {
        return new Cursor();
    }

    @Override
    public void clear() {
        if (size != 0) {
            Arrays.fill(hashes, 0);
            Arrays.fill(columns, null);
            size = 0;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof FloatObj2DoubleTable<?> t) || t.size() != size) {
            return false;
        }
        FloatObj2DoubleTable<C> other = (FloatObj2DoubleTable<C>) t;
        for (FloatObj2DoubleTableCursor<C> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            float row = cursor.row();
            C column = cursor.column();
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
                h += (31 * Float.hashCode(rows[i]) + columns[i].hashCode()) ^ Double.hashCode(values[i]);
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
        rows = new float[capacity];
        columns = new Object[capacity];
        hashes = new int[capacity];
        values = new double[capacity];
    }

    private int find(float row, C column, int hash) {
        float[] rows = this.rows;
        Object[] columns = this.columns;
        int[] hashes = this.hashes;
        int mask = hashes.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            int h = hashes[i];
            if (h == 0) {
                return -1;
            }
            if (h == hash && Float.floatToIntBits(rows[i]) == Float.floatToIntBits(row) && column.equals(columns[i])) {
                return i;
            }
        }
    }

    /**
     * Returns the slot holding the cell, or the complement of the slot to insert it into.
     */
    private int locate(float row, C column, int hash) {
        float[] rows = this.rows;
        Object[] columns = this.columns;
        int[] hashes = this.hashes;
        int mask = hashes.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            int h = hashes[i];
            if (h == 0) {
                return ~i;
            }
            if (h == hash && Float.floatToIntBits(rows[i]) == Float.floatToIntBits(row) && column.equals(columns[i])) {
                return i;
            }
        }
    }

    private void insert(int slot, int hash, float row, C column, double value) {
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
        float[] oldRows = rows;
        Object[] oldColumns = columns;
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
        float[] rows = this.rows;
        Object[] columns = this.columns;
        int[] hashes = this.hashes;
        double[] values = this.values;
        int mask = hashes.length - 1;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            for (;;) {
                if (hashes[pos] == 0) {
                    hashes[last] = 0;
                    columns[last] = null;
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
    private final class Cursor implements FloatObj2DoubleTableCursor<C> {

        private static final int NONE = -1;
        private static final int WRAPPED = -2;

        private int pos = hashes.length;
        private int remaining = size;
        private int current = NONE;
        private float[] wrappedRows;
        private Object[] wrappedColumns;
        private int wrappedCount;
        private float wrappedRow;
        private C wrappedColumn;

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
            int[] hashes = FloatObj2DoubleHashTable.this.hashes;
            while (--pos >= 0) {
                if (hashes[pos] != 0) {
                    current = pos;
                    return;
                }
            }
            current = WRAPPED;
            wrappedCount--;
            wrappedRow = wrappedRows[wrappedCount];
            wrappedColumn = (C) wrappedColumns[wrappedCount];
            wrappedColumns[wrappedCount] = null;
        }

        @Override
        public float row() {
            return switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> wrappedRow;
                default -> rows[current];
            };
        }

        @Override
        public C column() {
            return switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> wrappedColumn;
                default -> (C) columns[current];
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
                case WRAPPED -> FloatObj2DoubleHashTable.this.remove(wrappedRow, wrappedColumn);
                default -> {
                    size--;
                    shift(current, this);
                }
            }
            current = NONE;
        }

        void addWrapped(float row, Object column) {
            if (wrappedRows == null) {
                wrappedRows = new float[2];
                wrappedColumns = new Object[2];
            } else if (wrappedCount == wrappedRows.length) {
                wrappedRows = Arrays.copyOf(wrappedRows, wrappedCount << 1);
                wrappedColumns = Arrays.copyOf(wrappedColumns, wrappedCount << 1);
            }
            wrappedRows[wrappedCount] = row;
            wrappedColumns[wrappedCount++] = column;
        }

    }

}
