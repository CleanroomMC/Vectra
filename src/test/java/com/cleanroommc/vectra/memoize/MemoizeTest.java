/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.memoize;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.IntUnaryOperator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemoizeTest {

    @Test
    void supplierComputesOnceUntilReset() {
        AtomicInteger calls = new AtomicInteger();
        MemoizedSupplier<String> supplier = Memoize.supplier(() -> "v" + calls.incrementAndGet());
        assertThat(supplier.isComputed()).isFalse();
        assertThat(supplier.get()).isEqualTo("v1");
        assertThat(supplier.get()).isEqualTo("v1");
        assertThat(supplier.isComputed()).isTrue();
        supplier.reset();
        assertThat(supplier.get()).isEqualTo("v2");
    }

    @Test
    void failureCachesNothing() {
        AtomicInteger calls = new AtomicInteger();
        MemoizedIntSupplier supplier = Memoize.intSupplier(() -> {
            if (calls.incrementAndGet() == 1) {
                throw new IllegalStateException();
            }
            return 7;
        });
        assertThatThrownBy(supplier::getAsInt).isInstanceOf(IllegalStateException.class);
        assertThat(supplier.getAsInt()).isEqualTo(7);
        assertThat(supplier.getAsInt()).isEqualTo(7);
        assertThat(calls).hasValue(2);
    }

    @Test
    void lifetimeExpires() throws InterruptedException {
        AtomicInteger calls = new AtomicInteger();
        MemoizedLongSupplier supplier = Memoize.longSupplier(calls::incrementAndGet, Duration.ofMillis(20));
        assertThat(supplier.getAsLong()).isEqualTo(1);
        assertThat(supplier.getAsLong()).isEqualTo(1);
        Thread.sleep(40);
        assertThat(supplier.isComputed()).isFalse();
        assertThat(supplier.getAsLong()).isEqualTo(2);
        assertThatThrownBy(() -> Memoize.supplier(() -> 1, Duration.ZERO)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void concurrentFirstCallsComputeOnce() throws InterruptedException {
        AtomicInteger calls = new AtomicInteger();
        MemoizedSupplier<Object> supplier = Memoize.supplier(() -> {
            calls.incrementAndGet();
            return new Object();
        });
        CountDownLatch start = new CountDownLatch(1);
        Object[] seen = new Object[8];
        Thread[] threads = new Thread[seen.length];
        for (int i = 0; i < threads.length; i++) {
            int n = i;
            threads[i] = new Thread(() -> {
                try {
                    start.await();
                } catch (InterruptedException e) {
                    throw new IllegalStateException(e);
                }
                seen[n] = supplier.get();
            });
            threads[i].start();
        }
        start.countDown();
        for (Thread thread : threads) {
            thread.join();
        }
        assertThat(calls).hasValue(1);
        assertThat(seen).containsOnly(seen[0]);
    }

    @Test
    void functionsCacheResults() {
        AtomicInteger calls = new AtomicInteger();
        IntUnaryOperator square = Memoize.intUnaryOperator(x -> {
            calls.incrementAndGet();
            return x * x;
        });
        assertThat(square.applyAsInt(9)).isEqualTo(81);
        assertThat(square.applyAsInt(9)).isEqualTo(81);
        assertThat(square.applyAsInt(3)).isEqualTo(9);
        assertThat(calls).hasValue(2);

        Function<String, Integer> length = Memoize.function(s -> {
            calls.incrementAndGet();
            return s.length();
        });
        assertThat(length.apply("abc")).isEqualTo(3);
        assertThat(length.apply("abc")).isEqualTo(3);
        assertThat(calls).hasValue(3);
        assertThat(Memoize.<Long>longFunction(x -> x + 1).apply(4)).isEqualTo(5L);
        assertThat(Memoize.<String>toLongFunction(String::length).applyAsLong("ab")).isEqualTo(2);
    }

}
