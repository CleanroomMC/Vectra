/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Maps an {@code long} row and a {@code double} column to a result.
 *
 * @param <V> the result type
 */
@FunctionalInterface
public interface LongDoubleFunction<V> {

    /**
     * Applies this function to the given row and column.
     *
     * @param row the row
     * @param column the column
     * @return the function result
     */
    V apply(long row, double column);

}
