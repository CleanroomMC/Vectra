/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Accepts an {@code double} row, a {@code byte} column and a value object.
 *
 * @param <V> the value type
 */
@FunctionalInterface
public interface DoubleByteObjConsumer<V> {

    /**
     * Performs this operation on the given cell.
     *
     * @param row the row
     * @param column the column
     * @param value the value
     */
    void accept(double row, byte column, V value);

}
