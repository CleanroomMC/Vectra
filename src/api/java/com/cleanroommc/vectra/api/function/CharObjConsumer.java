/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Accepts an {@code char} key and an object value.
 *
 * @param <V> the value type
 */
@FunctionalInterface
public interface CharObjConsumer<V> {

    /**
     * Performs this operation on the given key and value.
     *
     * @param key the key
     * @param value the value
     */
    void accept(char key, V value);

}
