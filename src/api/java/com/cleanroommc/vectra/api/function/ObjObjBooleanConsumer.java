/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Accepts a row object, a column object and an {@code boolean} value.
 *
 * @param <R> the row type
 * @param <C> the column type
 */
@FunctionalInterface
public interface ObjObjBooleanConsumer<R, C> {

    /**
     * Performs this operation on the given cell.
     *
     * @param row the row
     * @param column the column
     * @param value the value
     */
    void accept(R row, C column, boolean value);

}
