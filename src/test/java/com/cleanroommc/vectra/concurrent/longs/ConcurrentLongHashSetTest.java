/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.longs;

import com.cleanroommc.vectra.Keys;
import com.cleanroommc.vectra.api.collection.longs.LongIterator;
import com.cleanroommc.vectra.api.list.longs.LongList;
import com.cleanroommc.vectra.api.set.longs.LongSet;
import com.cleanroommc.vectra.set.longs.LongHashSet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashSet;
import java.util.Set;
import java.util.SplittableRandom;

import static com.cleanroommc.vectra.Threads.THREADS;
import static com.cleanroommc.vectra.Threads.concurrently;
import static org.assertj.core.api.Assertions.assertThat;

class ConcurrentLongHashSetTest {

    @ParameterizedTest
    @CsvSource({ "1, 8", "2, 64", "3, 1000", "4, 100000", "5, 9223372036854775807" })
    void matchesHashSet(long seed, long range) {
        SplittableRandom random = new SplittableRandom(seed);
        ConcurrentLongHashSet set = new ConcurrentLongHashSet(1);
        Set<Long> ref = new HashSet<>();
        for (int op = 0; op < 100_000; op++) {
            long v = Keys.nextLong(random, range);
            switch (random.nextInt(8)) {
                case 0, 1, 2 -> assertThat(set.add(v)).isEqualTo(ref.add(v));
                case 3, 4 -> assertThat(set.removeValue(v)).isEqualTo(ref.remove(v));
                case 5 -> assertThat(set.contains(v)).isEqualTo(ref.contains(v));
                case 6 -> {
                    if (random.nextInt(50) == 0) {
                        long mod = random.nextInt(2, 6);
                        assertThat(set.removeIf(e -> e % mod == 0)).isEqualTo(ref.removeIf(e -> e % mod == 0));
                    }
                }
                default -> {
                    if (random.nextInt(50) == 0) {
                        int expected = set.size();
                        int seen = 0;
                        for (LongIterator it = set.iterator(); it.hasNext(); seen++) {
                            long e = it.nextLong();
                            assertThat(ref.contains(e)).isTrue();
                            if ((e & 1) == 0) {
                                it.remove();
                                ref.remove(e);
                            }
                        }
                        assertThat(seen).isEqualTo(expected);
                    }
                }
            }
            assertThat(set.size()).isEqualTo(ref.size());
        }
        assertThat(set.asSet()).isEqualTo(ref);
        assertThat(set.hashCode()).isEqualTo(ref.hashCode());
        assertThat(set.toLongArray()).containsExactlyInAnyOrder(ref.stream().mapToLong(Long::longValue).toArray());
        assertThat(set).isEqualTo(new LongHashSet(set));
    }

    @Test
    void addHasOneWinner() throws InterruptedException {
        ConcurrentLongHashSet set = new ConcurrentLongHashSet(1);
        int values = 20_000;
        boolean[][] added = new boolean[THREADS][values];
        concurrently(id -> {
            for (int v = 0; v < values; v++) {
                added[id][v] = set.add(v);
            }
        });
        assertThat(set.size()).isEqualTo(values);
        for (int v = 0; v < values; v++) {
            int winners = 0;
            for (int t = 0; t < THREADS; t++) {
                winners += added[t][v] ? 1 : 0;
            }
            assertThat(winners).isEqualTo(1);
        }
    }

    @Test
    void factories() {
        LongSet set = LongSet.concurrent();
        set.addAll(LongList.of(0, 1, 2));
        assertThat(set).isInstanceOf(ConcurrentLongHashSet.class).isEqualTo(LongSet.of(0, 1, 2));
        assertThat(LongSet.concurrent(10).isEmpty()).isTrue();
        set.clear();
        assertThat(set.isEmpty()).isTrue();
    }

}
