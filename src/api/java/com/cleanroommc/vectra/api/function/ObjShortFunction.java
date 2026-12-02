/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Maps a row object and an {@code short} column to a result.
 *
 * @param <R> the row type
 * @param <V> the result type
 */
@FunctionalInterface
public interface ObjShortFunction<R, V> {

    /**
     * Applies this function to the given row and column.
     *
     * @param row the row
     * @param column the column
     * @return the function result
     */
    V apply(R row, short column);

}
