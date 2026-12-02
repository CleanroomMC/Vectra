/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Maps a row object and an {@code float} column to a {@code float}.
 *
 * @param <R> the row type
 */
@FunctionalInterface
public interface ObjFloatToFloatFunction<R> {

    /**
     * Applies this function to the given row and column.
     *
     * @param row the row
     * @param column the column
     * @return the function result
     */
    float applyAsFloat(R row, float column);

}
