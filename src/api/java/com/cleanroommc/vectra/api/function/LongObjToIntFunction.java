/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Maps a {@code long} row and a column object to an {@code int}.
 *
 * @param <C> the column type
 */
@FunctionalInterface
public interface LongObjToIntFunction<C> {

    /**
     * Applies this function to the given row and column.
     *
     * @param row the row
     * @param column the column
     * @return the function result
     */
    int applyAsInt(long row, C column);

}
