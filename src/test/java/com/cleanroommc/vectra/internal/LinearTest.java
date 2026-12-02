/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class LinearTest {

    private static final int HALF = 1 << 29;
    private static final int FULLEST = Linear.maxFill(1 << 30);

    @ParameterizedTest
    @ValueSource(ints = { 0, 1, 4, 5, 8, 9, 1 << 20, (1 << 20) + 1, HALF - 1, HALF })
    void frozenTablesAreAtMostHalfFull(int size) {
        int capacity = Linear.frozenCapacityFor(size);
        assertThat(Integer.bitCount(capacity)).isOne();
        assertThat(capacity).isGreaterThanOrEqualTo(Linear.MIN_CAPACITY);
        assertThat((long) size * 2).isLessThanOrEqualTo(capacity);
    }

    @ParameterizedTest
    @ValueSource(ints = { HALF + 1, HALF + 2 })
    void frozenTablesPastHalfOfTheLargestUseIt(int size) {
        assertThat(Linear.frozenCapacityFor(size)).isEqualTo(1 << 30);
    }

    @Test
    void frozenTablesHoldWhatMutableTablesHold() {
        assertThat(Linear.frozenCapacityFor(FULLEST)).isEqualTo(1 << 30);
        assertThat(Linear.capacityFor(FULLEST)).isEqualTo(1 << 30);
        assertThatIllegalArgumentException().isThrownBy(() -> Linear.frozenCapacityFor(FULLEST + 1));
        assertThatIllegalArgumentException().isThrownBy(() -> Linear.frozenCapacityFor(Integer.MAX_VALUE));
        assertThatIllegalArgumentException().isThrownBy(() -> Linear.capacityFor(FULLEST + 1));
        assertThatIllegalArgumentException().isThrownBy(() -> Linear.capacityFor(Integer.MAX_VALUE));
    }

    @ParameterizedTest
    @ValueSource(ints = { 1, 24, 25, 24576, 24577, 65536, 98304, 98305, 1 << 20 })
    void weakTablesHoldWhatTheyAreSizedFor(int size) {
        int capacity = Linear.weakCapacityFor(size);
        assertThat(Integer.bitCount(capacity)).isOne();
        assertThat(size).isLessThanOrEqualTo(Linear.weakMaxFill(capacity));
    }

    @Test
    void weakTablesOf65536EntriesStayAt131072Slots() {
        int capacity = Linear.LOW_LOAD_DEFAULT_CAPACITY;
        while (65536 > Linear.weakMaxFill(capacity)) {
            capacity = Linear.lowLoadGrowCapacity(capacity);
        }
        assertThat(capacity).isEqualTo(1 << 17);
        assertThat(Linear.weakCapacityFor(65536)).isEqualTo(1 << 17);
    }

}
