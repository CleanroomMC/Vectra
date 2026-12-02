/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.trait;

/**
 * A collection with a defined encounter order that can be traversed backwards.
 *
 * @param <T> the type of the reversed view
 */
public interface Reversible<T> {

    /**
     * Returns a live view in reverse encounter order, as {@link java.util.SequencedCollection#reversed()} does. Writes
     * through the view reach this collection. Reversing the view returns this collection.
     *
     * @return a reversed view of this collection
     */
    T reversed();

}
