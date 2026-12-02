/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Accepts a row object, an {@code int} column and a {@code boolean} value.
 *
 * @param <R> the row type
 */
@FunctionalInterface
public interface ObjIntBooleanConsumer<R> {

    /**
     * Performs this operation on the given cell.
     *
     * @param row the row
     * @param column the column
     * @param value the value
     */
    void accept(R row, int column, boolean value);

}
