/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.trait;

/**
 * A collection whose backing storage can shrink to fit its contents.
 */
public interface Trimmable {

    /**
     * Shrinks the backing storage to the smallest size that holds the current contents, as
     * {@link java.util.ArrayList#trimToSize()} does. A hash table keeps its load factor, so it holds its current
     * entries without growing. Does nothing if the storage is already that small.
     */
    void trimToSize();

}
