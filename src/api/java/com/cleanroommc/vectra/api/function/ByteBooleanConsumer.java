/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Accepts an {@code byte} key and a {@code boolean} value.
 */
@FunctionalInterface
public interface ByteBooleanConsumer {

    /**
     * Performs this operation on the given key and value.
     *
     * @param key the key
     * @param value the value
     */
    void accept(byte key, boolean value);

}
