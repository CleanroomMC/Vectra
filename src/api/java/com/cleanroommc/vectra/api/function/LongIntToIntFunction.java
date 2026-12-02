/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Maps a {@code long} key and an {@code int} value to an {@code int}.
 */
@FunctionalInterface
public interface LongIntToIntFunction {

    /**
     * Applies this function to the given key and value.
     *
     * @param key the key
     * @param value the value
     * @return the function result
     */
    int applyAsInt(long key, int value);

}
