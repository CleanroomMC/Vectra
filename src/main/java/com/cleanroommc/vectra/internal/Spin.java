/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

public final class Spin {

    private static final int SPINS = 1024;

    private Spin() { }

    /**
     * Spins, then yields once {@code spins} passes {@value #SPINS}.
     *
     * @param spins how many times the caller has spun so far
     */
    public static void backOff(int spins) {
        if (spins < SPINS) {
            Thread.onSpinWait();
        } else {
            Thread.yield();
        }
    }

}
