/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.table.doubles;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.DoubleCharByteConsumer;
import com.cleanroommc.vectra.api.function.DoubleCharToByteFunction;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDoubleChar2ByteTable;
import com.cleanroommc.vectra.table.doubles.DoubleChar2ByteHashTable;

import java.util.Map;

/**
 * Map from a pair of keys, a row and a column, to a value. Each row and column pair holds at most one value, called a
 * cell. Grids, adjacency matrices and coordinate caches fit this shape without boxing the pair into one key.
 *
 * <p>Lookups that miss return {@code 0}.
 *
 * <p>Two tables of this type are equal when they hold the same cells. {@code hashCode} is the sum over all cells of
 * {@code (31 * hash(row) + hash(column)) ^ hash(value)}, with each part hashed as its boxed form would be.
 */
@VectraMetadata(kind = VectraKind.TABLE, genericArity = 0, jdkEquivalent = Map.class, keyType = double.class,
        columnType = char.class, valueType = byte.class)
public interface DoubleChar2ByteTable extends Vectra {

    /**
     * Returns an empty unmodifiable table.
     *
     * @return an empty unmodifiable table
     */
    static DoubleChar2ByteTable of() {
        return ImmutableDoubleChar2ByteTable.of();
    }

    /**
     * Returns an unmodifiable copy of {@code table}. Returns {@code table} itself if it is already
     * unmodifiable.
     *
     * @param table the cells to copy
     * @return an unmodifiable table containing the cells of {@code table}
     */
    static DoubleChar2ByteTable copyOf(DoubleChar2ByteTable table) {
        return ImmutableDoubleChar2ByteTable.copyOf(table);
    }

    /**
     * Returns a builder for an unmodifiable table.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new DoubleChar2ByteHashTable());
    }

    /**
     * Returns a builder for an unmodifiable table, sized for {@code expectedSize} cells.
     *
     * @param expectedSize the number of cells to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Builder builder(int expectedSize) {
        return new Builder(new DoubleChar2ByteHashTable(expectedSize));
    }

    /**
     * Returns a new, empty {@link DoubleChar2ByteHashTable}.
     *
     * @return a new table
     */
    static DoubleChar2ByteTable create() {
        return new DoubleChar2ByteHashTable();
    }

    /**
     * Returns a new, empty {@link DoubleChar2ByteHashTable} that holds {@code expectedSize} cells before it resizes.
     *
     * @param expectedSize the number of cells to expect
     * @return a new table
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static DoubleChar2ByteTable create(int expectedSize) {
        return new DoubleChar2ByteHashTable(expectedSize);
    }

    /**
     * Returns the number of cells.
     *
     * @return the number of cells
     */
    int size();

    /**
     * Returns {@code true} if this table holds no cells.
     *
     * @return {@code true} if empty
     */
    default boolean isEmpty() {
        return size() == 0;
    }

    /**
     * Returns the value of a cell, or {@code 0} if it is missing.
     *
     * @param row the row
     * @param column the column
     * @return the value, or {@code 0}
     */
    byte get(double row, char column);

    /**
     * Returns the value of a cell, or {@code fallback} if it is missing.
     *
     * @param row the row
     * @param column the column
     * @param fallback the value to return on a miss
     * @return the value, or {@code fallback}
     */
    byte getOrDefault(double row, char column, byte fallback);

    /**
     * Returns {@code true} if this table holds a cell at {@code row} and {@code column}.
     *
     * @param row the row
     * @param column the column
     * @return {@code true} if the cell exists
     */
    boolean contains(double row, char column);

    /**
     * Sets the value of a cell.
     *
     * @param row the row
     * @param column the column
     * @param value the value
     * @return the previous value, or {@code 0} if the cell was missing
     */
    byte put(double row, char column, byte value);

    /**
     * Removes a cell.
     *
     * @param row the row
     * @param column the column
     * @return the removed value, or {@code 0} if the cell was missing
     */
    byte remove(double row, char column);

    /**
     * Adds {@code delta} to the value of a cell, treating a missing cell as {@code 0}.
     *
     * @param row the row
     * @param column the column
     * @param delta the amount to add
     * @return the new value
     */
    byte addAndGet(double row, char column, byte delta);

    /**
     * Returns the value of a cell, first computing and storing it if the cell is missing.
     *
     * @param row the row
     * @param column the column
     * @param mapping computes the value from the row and column
     * @return the existing or computed value
     */
    byte computeIfAbsent(double row, char column, DoubleCharToByteFunction mapping);

    /**
     * Calls {@code action} for each cell.
     *
     * @param action the action to perform
     */
    void forEach(DoubleCharByteConsumer action);

    /**
     * Returns a cursor over the cells, which can update values and remove cells as it goes.
     *
     * @return a new cursor
     */
    DoubleChar2ByteTableCursor cursor();

    /**
     * Removes every cell.
     */
    void clear();

    /**
     * Collects cells for an unmodifiable table. Each builder builds once.
     */
    final class Builder {

        private DoubleChar2ByteHashTable target;

        private Builder(DoubleChar2ByteHashTable target) {
            this.target = target;
        }

        /**
         * Puts one cell.
         *
         * @param row the row
         * @param column the column
         * @param value the value
         * @return this builder
         * @throws IllegalArgumentException if the cell was already put
         * @throws IllegalStateException if this builder already built
         */
        public Builder put(double row, char column, byte value) {
            DoubleChar2ByteHashTable target = target();
            if (target.contains(row, column)) {
                throw new IllegalArgumentException("Duplicate cell: (" + row + ", " + column + ")");
            }
            target.put(row, column, value);
            return this;
        }

        /**
         * Puts every cell of {@code cells}.
         *
         * @param cells the cells
         * @return this builder
         * @throws IllegalArgumentException if a cell was already put
         * @throws IllegalStateException if this builder already built
         */
        public Builder putAll(DoubleChar2ByteTable cells) {
            cells.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable table.
         *
         * @return the table
         * @throws IllegalStateException if this builder already built
         */
        public DoubleChar2ByteTable build() {
            DoubleChar2ByteTable built = ImmutableDoubleChar2ByteTable.wrap(target());
            target = null;
            return built;
        }

        private DoubleChar2ByteHashTable target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
