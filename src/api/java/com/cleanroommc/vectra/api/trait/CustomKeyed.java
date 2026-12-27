/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.trait;

import com.cleanroommc.vectra.api.function.HashStrategy;

/**
 * A map that hashes and compares its keys with a {@link HashStrategy} in place of their own {@code hashCode} and
 * {@code equals}. A copy needs the same strategy to keep the same keys distinct.
 *
 * <p>Unmodifiable copies of such a map carry this trait too. JDK views, such as {@code asMap()}, do not.
 *
 * @param <K> the key type
 */
public interface CustomKeyed<K> {

    /**
     * Returns the strategy that hashes and compares the keys.
     *
     * @return the strategy
     */
    HashStrategy<? super K> strategy();

}
