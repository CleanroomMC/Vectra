/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.table.objs;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.ObjObjObjConsumer;
import com.cleanroommc.vectra.immutable.objs.ImmutableObjObj2ObjTable;
import com.cleanroommc.vectra.table.objs.ObjObj2ObjHashTable;

import java.util.Map;
import java.util.function.BiFunction;

/**
 * Map from a pair of keys, a row and a column, to a value. Each row and column pair holds at most one value, called a
 * cell. Grids, adjacency matrices and coordinate caches fit this shape without boxing the pair into one key.
 *
 * <p>Lookups that miss return {@code null}.
 *
 * <p>Values must not be {@code null}.
 *
 * <p>Rows and columns are compared with {@code equals} and must not be {@code null}.
 *
 * <p>Two tables of this type are equal when they hold the same cells. {@code hashCode} is the sum over all cells of
 * {@code (31 * hash(row) + hash(column)) ^ hash(value)}, with each part hashed as its boxed form would be.
 *
 * @param <R> the row type
 * @param <C> the column type
 * @param <V> the value type
 */
@VectraMetadata(kind = VectraKind.TABLE, genericArity = 3, jdkEquivalent = Map.class, keyType = Object.class,
        columnType = Object.class, valueType = Object.class)
public interface ObjObj2ObjTable<R, C, V> extends Vectra {

    /**
     * Returns an empty unmodifiable table.
     *
     * @param <R> the row type
     * @param <C> the column type
     * @param <V> the value type
     * @return an empty unmodifiable table
     */
    static <R, C, V> ObjObj2ObjTable<R, C, V> of() {
        return ImmutableObjObj2ObjTable.of();
    }

    /**
     * Returns an unmodifiable copy of {@code table}. Returns {@code table} itself if it is already
     * unmodifiable.
     *
     * @param <R> the row type
     * @param <C> the column type
     * @param <V> the value type
     * @param table the cells to copy
     * @return an unmodifiable table containing the cells of {@code table}
     */
    static <R, C, V> ObjObj2ObjTable<R, C, V> copyOf(ObjObj2ObjTable<R, C, V> table) {
        return ImmutableObjObj2ObjTable.copyOf(table);
    }

    /**
     * Returns a builder for an unmodifiable table.
     *
     * @param <R> the row type
     * @param <C> the column type
     * @param <V> the value type
     * @return a new builder
     */
    static <R, C, V> Builder<R, C, V> builder() {
        return new Builder<>(new ObjObj2ObjHashTable<>());
    }

    /**
     * Returns a builder for an unmodifiable table, sized for {@code expectedSize} cells.
     *
     * @param <R> the row type
     * @param <C> the column type
     * @param <V> the value type
     * @param expectedSize the number of cells to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <R, C, V> Builder<R, C, V> builder(int expectedSize) {
        return new Builder<>(new ObjObj2ObjHashTable<>(expectedSize));
    }

    /**
     * Returns a new, empty {@link ObjObj2ObjHashTable}.
     *
     * @param <R> the row type
     * @param <C> the column type
     * @param <V> the value type
     * @return a new table
     */
    static <R, C, V> ObjObj2ObjTable<R, C, V> create() {
        return new ObjObj2ObjHashTable<>();
    }

    /**
     * Returns a new, empty {@link ObjObj2ObjHashTable} that holds {@code expectedSize} cells before it resizes.
     *
     * @param <R> the row type
     * @param <C> the column type
     * @param <V> the value type
     * @param expectedSize the number of cells to expect
     * @return a new table
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <R, C, V> ObjObj2ObjTable<R, C, V> create(int expectedSize) {
        return new ObjObj2ObjHashTable<>(expectedSize);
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
     * Returns the value of a cell, or {@code null} if it is missing.
     *
     * @param row the row
     * @param column the column
     * @return the value, or {@code null}
     */
    V get(R row, C column);

    /**
     * Returns the value of a cell, or {@code fallback} if it is missing.
     *
     * @param row the row
     * @param column the column
     * @param fallback the value to return on a miss
     * @return the value, or {@code fallback}
     */
    V getOrDefault(R row, C column, V fallback);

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
     * @return the previous value, or {@code null} if the cell was missing
     */
    V put(R row, C column, V value);

    /**
     * Removes a cell.
     *
     * @param row the row
     * @param column the column
     * @return the removed value, or {@code null} if the cell was missing
     */
    V remove(R row, C column);

    /**
     * Returns the value of a cell, first computing and storing it if the cell is missing. A {@code null}
     * result stores nothing.
     *
     * @param row the row
     * @param column the column
     * @param mapping computes the value from the row and column
     * @return the existing or computed value
     */
    V computeIfAbsent(R row, C column, BiFunction<? super R, ? super C, ? extends V> mapping);

    /**
     * Calls {@code action} for each cell.
     *
     * @param action the action to perform
     */
    void forEach(ObjObjObjConsumer<? super R, ? super C, ? super V> action);

    /**
     * Returns a cursor over the cells, which can update values and remove cells as it goes.
     *
     * @return a new cursor
     */
    ObjObj2ObjTableCursor<R, C, V> cursor();

    /**
     * Removes every cell.
     */
    void clear();

    /**
     * Collects cells for an unmodifiable table. Each builder builds once.
     *
     * @param <R> the row type
     * @param <C> the column type
     * @param <V> the value type
     */
    final class Builder<R, C, V> {

        private ObjObj2ObjHashTable<R, C, V> target;

        private Builder(ObjObj2ObjHashTable<R, C, V> target) {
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
         * @throws NullPointerException if {@code value} is {@code null}
         */
        public Builder<R, C, V> put(R row, C column, V value) {
            ObjObj2ObjHashTable<R, C, V> target = target();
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
        public Builder<R, C, V> putAll(ObjObj2ObjTable<R, C, V> cells) {
            cells.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable table.
         *
         * @return the table
         * @throws IllegalStateException if this builder already built
         */
        public ObjObj2ObjTable<R, C, V> build() {
            ObjObj2ObjTable<R, C, V> built = ImmutableObjObj2ObjTable.wrap(target());
            target = null;
            return built;
        }

        private ObjObj2ObjHashTable<R, C, V> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
