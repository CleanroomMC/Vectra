/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Maps an object key and a {@code long} value to a {@code long}.
 *
 * @param <K> the key type
 */
@FunctionalInterface
public interface ObjLongToLongFunction<K> {

    /**
     * Applies this function to the given key and value.
     *
     * @param key the key
     * @param value the value
     * @return the function result
     */
    long applyAsLong(K key, long value);

}
