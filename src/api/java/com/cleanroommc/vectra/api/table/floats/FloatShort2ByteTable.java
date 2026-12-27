/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.table.floats;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.FloatShortByteConsumer;
import com.cleanroommc.vectra.api.function.FloatShortToByteFunction;
import com.cleanroommc.vectra.immutable.floats.ImmutableFloatShort2ByteTable;
import com.cleanroommc.vectra.table.floats.FloatShort2ByteHashTable;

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
@VectraMetadata(kind = VectraKind.TABLE, genericArity = 0, jdkEquivalent = Map.class,
        keyType = float.class, columnType = short.class, valueType = byte.class)
public interface FloatShort2ByteTable extends Vectra {

    /**
     * Returns an empty unmodifiable table.
     *
     * @return an empty unmodifiable table
     */
    static FloatShort2ByteTable of() {
        return ImmutableFloatShort2ByteTable.of();
    }

    /**
     * Returns an unmodifiable copy of {@code table}. Returns {@code table} itself if it is already
     * unmodifiable.
     *
     * @param table the cells to copy
     * @return an unmodifiable table containing the cells of {@code table}
     */
    static FloatShort2ByteTable copyOf(FloatShort2ByteTable table) {
        return ImmutableFloatShort2ByteTable.copyOf(table);
    }

    /**
     * Returns a builder for an unmodifiable table.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new FloatShort2ByteHashTable());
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
        return new Builder(new FloatShort2ByteHashTable(expectedSize));
    }

    /**
     * Returns a new, empty {@link FloatShort2ByteHashTable}.
     *
     * @return a new table
     */
    static FloatShort2ByteTable create() {
        return new FloatShort2ByteHashTable();
    }

    /**
     * Returns a new, empty {@link FloatShort2ByteHashTable} that holds {@code expectedSize} cells before it resizes.
     *
     * @param expectedSize the number of cells to expect
     * @return a new table
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static FloatShort2ByteTable create(int expectedSize) {
        return new FloatShort2ByteHashTable(expectedSize);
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
    byte get(float row, short column);

    /**
     * Returns the value of a cell, or {@code fallback} if it is missing.
     *
     * @param row the row
     * @param column the column
     * @param fallback the value to return on a miss
     * @return the value, or {@code fallback}
     */
    byte getOrDefault(float row, short column, byte fallback);

    /**
     * Returns {@code true} if this table holds a cell at {@code row} and {@code column}.
     *
     * @param row the row
     * @param column the column
     * @return {@code true} if the cell exists
     */
    boolean contains(float row, short column);

    /**
     * Sets the value of a cell.
     *
     * @param row the row
     * @param column the column
     * @param value the value
     * @return the previous value, or {@code 0} if the cell was missing
     */
    byte put(float row, short column, byte value);

    /**
     * Removes a cell.
     *
     * @param row the row
     * @param column the column
     * @return the removed value, or {@code 0} if the cell was missing
     */
    byte remove(float row, short column);

    /**
     * Adds {@code delta} to the value of a cell, treating a missing cell as {@code 0}.
     *
     * @param row the row
     * @param column the column
     * @param delta the amount to add
     * @return the new value
     */
    byte addAndGet(float row, short column, byte delta);

    /**
     * Returns the value of a cell, first computing and storing it if the cell is missing.
     *
     * @param row the row
     * @param column the column
     * @param mapping computes the value from the row and column
     * @return the existing or computed value
     */
    byte computeIfAbsent(float row, short column, FloatShortToByteFunction mapping);

    /**
     * Calls {@code action} for each cell.
     *
     * @param action the action to perform
     */
    void forEach(FloatShortByteConsumer action);

    /**
     * Returns a cursor over the cells, which can update values and remove cells as it goes.
     *
     * @return a new cursor
     */
    FloatShort2ByteTableCursor cursor();

    /**
     * Removes every cell.
     */
    void clear();

    /**
     * Collects cells for an unmodifiable table. Each builder builds once.
     */
    final class Builder {

        private FloatShort2ByteHashTable target;

        private Builder(FloatShort2ByteHashTable target) {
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
        public Builder put(float row, short column, byte value) {
            FloatShort2ByteHashTable target = target();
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
        public Builder putAll(FloatShort2ByteTable cells) {
            cells.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable table.
         *
         * @return the table
         * @throws IllegalStateException if this builder already built
         */
        public FloatShort2ByteTable build() {
            FloatShort2ByteTable built = ImmutableFloatShort2ByteTable.wrap(target());
            target = null;
            return built;
        }

        private FloatShort2ByteHashTable target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
