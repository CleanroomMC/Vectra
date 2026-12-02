/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.trait;

/**
 * A collection that holds its elements or keys weakly, and drops them once the garbage collector clears them.
 */
public interface Expungeable {

    /**
     * Removes the entries whose referents the garbage collector has cleared. {@code size} and writes do this too,
     * so call it to release cleared entries in a collection that is otherwise only read.
     */
    void expunge();

}
