/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Accepts a row object, a column object and an object value.
 *
 * @param <R> the row type
 * @param <C> the column type
 * @param <V> the value type
 */
@FunctionalInterface
public interface ObjObjObjConsumer<R, C, V> {

    /**
     * Performs this operation on the given cell.
     *
     * @param row the row
     * @param column the column
     * @param value the value
     */
    void accept(R row, C column, V value);

}
