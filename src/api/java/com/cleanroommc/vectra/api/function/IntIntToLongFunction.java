/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Maps two {@code int} arguments to a {@code long}.
 */
@FunctionalInterface
public interface IntIntToLongFunction {

    /**
     * Applies this function to the given arguments.
     *
     * @param a the first argument
     * @param b the second argument
     * @return the function result
     */
    long applyAsLong(int a, int b);

}
