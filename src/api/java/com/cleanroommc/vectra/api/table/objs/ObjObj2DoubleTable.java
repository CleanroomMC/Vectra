/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.table.objs;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.ObjObjDoubleConsumer;
import com.cleanroommc.vectra.immutable.objs.ImmutableObjObj2DoubleTable;
import com.cleanroommc.vectra.table.objs.ObjObj2DoubleHashTable;

import java.util.Map;
import java.util.function.ToDoubleBiFunction;

/**
 * Map from a pair of keys, a row and a column, to a value. Each row and column pair holds at most one value, called a
 * cell. Grids, adjacency matrices and coordinate caches fit this shape without boxing the pair into one key.
 *
 * <p>Lookups that miss return {@code 0}.
 *
 * <p>Rows and columns are compared with {@code equals} and must not be {@code null}.
 *
 * <p>Two tables of this type are equal when they hold the same cells. {@code hashCode} is the sum over all cells of
 * {@code (31 * hash(row) + hash(column)) ^ hash(value)}, with each part hashed as its boxed form would be.
 *
 * @param <R> the row type
 * @param <C> the column type
 */
@VectraMetadata(kind = VectraKind.TABLE, genericArity = 2, jdkEquivalent = Map.class,
        keyType = Object.class, columnType = Object.class, valueType = double.class)
public interface ObjObj2DoubleTable<R, C> extends Vectra {

    /**
     * Returns an empty unmodifiable table.
     *
     * @param <R> the row type
     * @param <C> the column type
     * @return an empty unmodifiable table
     */
    static <R, C> ObjObj2DoubleTable<R, C> of() {
        return ImmutableObjObj2DoubleTable.of();
    }

    /**
     * Returns an unmodifiable copy of {@code table}. Returns {@code table} itself if it is already
     * unmodifiable.
     *
     * @param <R> the row type
     * @param <C> the column type
     * @param table the cells to copy
     * @return an unmodifiable table containing the cells of {@code table}
     */
    static <R, C> ObjObj2DoubleTable<R, C> copyOf(ObjObj2DoubleTable<R, C> table) {
        return ImmutableObjObj2DoubleTable.copyOf(table);
    }

    /**
     * Returns a builder for an unmodifiable table.
     *
     * @param <R> the row type
     * @param <C> the column type
     * @return a new builder
     */
    static <R, C> Builder<R, C> builder() {
        return new Builder<>(new ObjObj2DoubleHashTable<>());
    }

    /**
     * Returns a builder for an unmodifiable table, sized for {@code expectedSize} cells.
     *
     * @param <R> the row type
     * @param <C> the column type
     * @param expectedSize the number of cells to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <R, C> Builder<R, C> builder(int expectedSize) {
        return new Builder<>(new ObjObj2DoubleHashTable<>(expectedSize));
    }

    /**
     * Returns a new, empty {@link ObjObj2DoubleHashTable}.
     *
     * @param <R> the row type
     * @param <C> the column type
     * @return a new table
     */
    static <R, C> ObjObj2DoubleTable<R, C> create() {
        return new ObjObj2DoubleHashTable<>();
    }

    /**
     * Returns a new, empty {@link ObjObj2DoubleHashTable} that holds {@code expectedSize} cells before it resizes.
     *
     * @param <R> the row type
     * @param <C> the column type
     * @param expectedSize the number of cells to expect
     * @return a new table
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <R, C> ObjObj2DoubleTable<R, C> create(int expectedSize) {
        return new ObjObj2DoubleHashTable<>(expectedSize);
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
    double get(R row, C column);

    /**
     * Returns the value of a cell, or {@code fallback} if it is missing.
     *
     * @param row the row
     * @param column the column
     * @param fallback the value to return on a miss
     * @return the value, or {@code fallback}
     */
    double getOrDefault(R row, C column, double fallback);

    /**
     * Returns {@code true} if this table holds a cell at {@code row} and {@code column}.
     *
     * @param row the row
     * @param column the column
     * @return {@code true} if the cell exists
     */
    boolean contains(R row, C column);

    /**
     * Sets the value of a cell.
     *
     * @param row the row
     * @param column the column
     * @param value the value
     * @return the previous value, or {@code 0} if the cell was missing
     */
    double put(R row, C column, double value);

    /**
     * Removes a cell.
     *
     * @param row the row
     * @param column the column
     * @return the removed value, or {@code 0} if the cell was missing
     */
    double remove(R row, C column);

    /**
     * Adds {@code delta} to the value of a cell, treating a missing cell as {@code 0}.
     *
     * @param row the row
     * @param column the column
     * @param delta the amount to add
     * @return the new value
     */
    double addAndGet(R row, C column, double delta);

    /**
     * Returns the value of a cell, first computing and storing it if the cell is missing.
     *
     * @param row the row
     * @param column the column
     * @param mapping computes the value from the row and column
     * @return the existing or computed value
     */
    double computeIfAbsent(R row, C column, ToDoubleBiFunction<? super R, ? super C> mapping);

    /**
     * Calls {@code action} for each cell.
     *
     * @param action the action to perform
     */
    void forEach(ObjObjDoubleConsumer<? super R, ? super C> action);

    /**
     * Returns a cursor over the cells, which can update values and remove cells as it goes.
     *
     * @return a new cursor
     */
    ObjObj2DoubleTableCursor<R, C> cursor();

    /**
     * Removes every cell.
     */
    void clear();

    /**
     * Collects cells for an unmodifiable table. Each builder builds once.
     *
     * @param <R> the row type
     * @param <C> the column type
     */
    final class Builder<R, C> {

        private ObjObj2DoubleHashTable<R, C> target;

        private Builder(ObjObj2DoubleHashTable<R, C> target) {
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
        public Builder<R, C> put(R row, C column, double value) {
            ObjObj2DoubleHashTable<R, C> target = target();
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
        public Builder<R, C> putAll(ObjObj2DoubleTable<R, C> cells) {
            cells.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable table.
         *
         * @return the table
         * @throws IllegalStateException if this builder already built
         */
        public ObjObj2DoubleTable<R, C> build() {
            ObjObj2DoubleTable<R, C> built = ImmutableObjObj2DoubleTable.wrap(target());
            target = null;
            return built;
        }

        private ObjObj2DoubleHashTable<R, C> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
