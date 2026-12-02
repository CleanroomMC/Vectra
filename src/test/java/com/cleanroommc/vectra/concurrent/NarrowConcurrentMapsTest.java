/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent;

import com.cleanroommc.vectra.concurrent.bytes.ConcurrentByte2IntHashMap;
import com.cleanroommc.vectra.concurrent.ints.ConcurrentInt2ShortHashMap;
import com.cleanroommc.vectra.concurrent.shorts.ConcurrentShort2IntHashMap;
import com.cleanroommc.vectra.concurrent.shorts.ConcurrentShort2LongHashMap;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.IntPredicate;

import static com.cleanroommc.vectra.Threads.THREADS;
import static com.cleanroommc.vectra.Threads.concurrently;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Covers the packed and direct layouts used for narrow keys and values.
 */
class NarrowConcurrentMapsTest {

    private static final int SHORTS = 1 << 16;

    /**
     * Runs {@code check} on a reader thread while writers churn, and fails if any read does not hold.
     */
    private static void churn(IntPredicate check, Runnable writers) throws InterruptedException {
        AtomicBoolean stop = new AtomicBoolean();
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread reader = new Thread(() -> {
            for (int k = 0; !stop.get(); k = (k + 7919) & (SHORTS - 1)) {
                if (!check.test(k)) {
                    throw new IllegalStateException("Bad read for key " + k);
                }
            }
        });
        reader.setUncaughtExceptionHandler((_, e) -> failure.set(e));
        reader.start();
        writers.run();
        stop.set(true);
        reader.join();
        assertThat(failure.get()).isNull();
    }

    private static int intValue(int k) {
        return ~k << 16 | k;
    }

    private static long longValue(int k) {
        return (long) ~k << 32 | k;
    }

    @Test
    void shortKeysChurnDuringGrowth() throws InterruptedException {
        ConcurrentShort2IntHashMap map = new ConcurrentShort2IntHashMap(1);
        int perThread = SHORTS / THREADS;
        churn(k -> {
            int v = map.get((short) k);
            return v == 0 || v == intValue(k);
        }, () -> {
            try {
                concurrently(id -> {
                    for (int round = 0; round < 3; round++) {
                        for (int k = id * perThread; k < (id + 1) * perThread; k++) {
                            map.put((short) k, intValue(k));
                        }
                        for (int k = id * perThread; k < (id + 1) * perThread; k += 2) {
                            if (map.remove((short) k) != intValue(k)) {
                                throw new IllegalStateException("Lost key " + k);
                            }
                        }
                    }
                });
            } catch (InterruptedException e) {
                throw new AssertionError(e);
            }
        });
        assertThat(map.size()).isEqualTo(THREADS * perThread / 2);
        for (int k = 1; k < THREADS * perThread; k += 2) {
            assertThat(map.get((short) k)).isEqualTo(intValue(k));
        }
    }

    @Test
    void shortKeysLongValuesNeverTear() throws InterruptedException {
        ConcurrentShort2LongHashMap map = new ConcurrentShort2LongHashMap(1);
        int perThread = SHORTS / THREADS;
        churn(k -> {
            long v = map.get((short) k);
            return v == 0 || v == longValue(k);
        }, () -> {
            try {
                concurrently(id -> {
                    for (int round = 0; round < 3; round++) {
                        for (int k = id * perThread; k < (id + 1) * perThread; k++) {
                            map.put((short) k, longValue(k));
                        }
                        for (int k = id * perThread; k < (id + 1) * perThread; k += 2) {
                            if (map.remove((short) k) != longValue(k)) {
                                throw new IllegalStateException("Lost key " + k);
                            }
                        }
                    }
                });
            } catch (InterruptedException e) {
                throw new AssertionError(e);
            }
        });
        assertThat(map.size()).isEqualTo(THREADS * perThread / 2);
        map.forEach((k, v) -> assertThat(v).isEqualTo(longValue(k & 0xFFFF)));
    }

    @Test
    void intKeysShortValuesCountExactly() throws InterruptedException {
        ConcurrentInt2ShortHashMap map = new ConcurrentInt2ShortHashMap(1);
        int keys = 20_000;
        concurrently(id -> {
            for (int k = 0; k < keys; k++) {
                map.addAndGet((k + id * 31) % keys, (short) 1);
            }
        });
        assertThat(map.size()).isEqualTo(keys);
        for (int k = 0; k < keys; k++) {
            assertThat(map.get(k)).isEqualTo((short) THREADS);
        }
        map.put(-5, (short) -1);
        assertThat(map.get(-5)).isEqualTo((short) -1);
        assertThat(map.asMap().remove(-5, (short) -1)).isTrue();
        assertThat(map.containsKey(-5)).isFalse();
    }

    @Test
    void byteKeysCountExactly() throws InterruptedException {
        ConcurrentByte2IntHashMap map = new ConcurrentByte2IntHashMap();
        assertThat(map.remove((byte) 3)).isZero();
        concurrently(id -> {
            for (int round = 0; round < 1000; round++) {
                for (int k = 0; k < 256; k++) {
                    map.addAndGet((byte) (k + id), 1);
                }
            }
        });
        assertThat(map.size()).isEqualTo(256);
        for (int k = 0; k < 256; k++) {
            assertThat(map.get((byte) k)).isEqualTo(THREADS * 1000);
        }
    }

}
