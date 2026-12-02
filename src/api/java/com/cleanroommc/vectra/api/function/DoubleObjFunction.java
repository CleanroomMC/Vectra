/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Maps an {@code double} key and an object value to a result.
 *
 * @param <V> the value type
 * @param <R> the result type
 */
@FunctionalInterface
public interface DoubleObjFunction<V, R> {

    /**
     * Applies this function to the given key and value.
     *
     * @param key the key
     * @param value the value
     * @return the function result
     */
    R apply(double key, V value);

}
