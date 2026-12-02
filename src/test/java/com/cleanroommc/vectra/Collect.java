/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import java.util.function.IntSupplier;

import static org.assertj.core.api.Assertions.assertThat;

public final class Collect {

    private Collect() { }

    /**
     * Runs the garbage collector until {@code size} reports {@code expected}, failing after a few seconds.
     *
     * @param size reads the size of a weak collection
     * @param expected the size once every unreachable key is gone
     */
    public static void awaitSize(IntSupplier size, int expected) throws InterruptedException {
        for (int i = 0; i < 100 && size.getAsInt() != expected; i++) {
            System.gc();
            Thread.sleep(20);
        }
        assertThat(size.getAsInt()).isEqualTo(expected);
    }

}
