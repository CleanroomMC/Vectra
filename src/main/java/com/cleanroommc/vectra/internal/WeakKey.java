/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;

/**
 * Weak reference to a key that remembers the hash its map probes with, so a cleared entry can still be found by its
 * probe chain once its reference comes off the queue.
 */
public final class WeakKey extends WeakReference<Object> {

    public final int hash;

    public WeakKey(Object key, int hash, ReferenceQueue<Object> queue) {
        super(key, queue);
        this.hash = hash;
    }

}
