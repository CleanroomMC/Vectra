/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Maps a row object and an {@code double} column to a {@code byte}.
 *
 * @param <R> the row type
 */
@FunctionalInterface
public interface ObjDoubleToByteFunction<R> {

    /**
     * Applies this function to the given row and column.
     *
     * @param row the row
     * @param column the column
     * @return the function result
     */
    byte applyAsByte(R row, double column);

}
