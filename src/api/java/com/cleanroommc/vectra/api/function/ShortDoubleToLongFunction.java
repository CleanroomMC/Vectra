/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Maps an {@code int} key and a {@code long} value to a {@code long}.
 */
@FunctionalInterface
public interface ShortDoubleToLongFunction {

    /**
     * Applies this function to the given key and value.
     *
     * @param key the key
     * @param value the value
     * @return the function result
     */
    long applyAsLong(short key, double value);

}
