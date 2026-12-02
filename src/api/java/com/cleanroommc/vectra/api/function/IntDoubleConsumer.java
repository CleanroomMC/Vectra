/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Accepts an {@code int} key and a {@code double} value.
 */
@FunctionalInterface
public interface IntDoubleConsumer {

    /**
     * Performs this operation on the given key and value.
     *
     * @param key the key
     * @param value the value
     */
    void accept(int key, double value);

}
