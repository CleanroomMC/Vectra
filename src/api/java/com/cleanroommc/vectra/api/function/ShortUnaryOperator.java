/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.function;

/**
 * Operation on a single {@code short} operand that produces a {@code short} result.
 */
@FunctionalInterface
public interface ShortUnaryOperator {

    /**
     * Applies this operator to the given operand.
     *
     * @param operand the operand
     * @return the operator result
     */
    short applyAsShort(short operand);

}
