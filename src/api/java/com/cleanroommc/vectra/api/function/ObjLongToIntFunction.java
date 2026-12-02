/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Maps a row object and a {@code long} column to an {@code int}.
 *
 * @param <R> the row type
 */
@FunctionalInterface
public interface ObjLongToIntFunction<R> {

    /**
     * Applies this function to the given row and column.
     *
     * @param row the row
     * @param column the column
     * @return the function result
     */
    int applyAsInt(R row, long column);

}
