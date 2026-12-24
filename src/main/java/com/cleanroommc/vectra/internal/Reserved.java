/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

/**
 * Stands in for a value while the mapping function of its key runs. Readers see the previous value, writers wait.
 */
public final class Reserved {

    // Null if the key was absent
    public final Object previous;
    private final Thread owner = Thread.currentThread();

    public Reserved(Object previous) {
        this.previous = previous;
    }

    /**
     * @param spins how many times the caller has paused so far
     * @throws IllegalStateException if the current thread is the holder
     */
    public void await(int spins) {
        if (owner == Thread.currentThread()) {
            throw Reservation.recursion();
        }
        Reservation.pause(spins);
    }

}
