/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.table.chars;

import com.cleanroommc.vectra.api.trait.Cursor;

/**
 * Cursor over the cells of a {@link CharObj2ObjTable}. Call {@link #next()} before reading the current cell.
 *
 * @param <C> the column type
 * @param <V> the value type
 */
public interface CharObj2ObjTableCursor<C, V> extends Cursor {

    /**
     * Returns the row of the current cell.
     *
     * @return the row
     * @throws IllegalStateException if there is no current cell
     */
    char row();

    /**
     * Returns the column of the current cell.
     *
     * @return the column
     * @throws IllegalStateException if there is no current cell
     */
    C column();

    /**
     * Returns the value of the current cell.
     *
     * @return the value
     * @throws IllegalStateException if there is no current cell
     */
    V value();

    /**
     * Replaces the value of the current cell.
     *
     * @param value the new value
     * @throws IllegalStateException if there is no current cell
     */
    void value(V value);

}
