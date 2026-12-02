/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Progress of a resize while one of its threads is stalled.
 */
@Timeout(30)
class GenerationTest {

    @Test
    void objectGrowthRoundsOnceAfterOvershootingFill() {
        Owner owner = new Owner();
        Slots slots = new Slots(owner, 8192, true);
        owner.table.set(slots);
        slots.grow();
        assertThat(slots.next.mask + 1).isEqualTo(16384);
    }

    @Test
    void stalledCopierDoesNotHoldUpTheResize() throws InterruptedException {
        Owner owner = new Owner();
        Slots first = owner.table.get();
        Thread stalled = Thread.ofPlatform().daemon().start(() -> {
            owner.stalls.set(Thread.currentThread());
            first.advance();
        });
        owner.reached.await();

        Slots next = first.advance();
        assertThat(owner.table).hasValue(next);
        assertThat(stalled.isAlive()).isTrue();

        // The late helper finds every slot copied, so it must not count any of them again
        owner.resume.countDown();
        stalled.join();
        assertThat(owner.table).hasValue(next);
        assertThat(owner.copies).hasValue(first.mask + 1);
    }

    @Test
    void waiterTakesOverAFailedAllocation() throws InterruptedException {
        Owner owner = new Owner();
        Slots first = owner.table.get();
        AtomicReference<Throwable> failure = new AtomicReference<>();
        owner.failing = true;
        Thread allocator = Thread.ofPlatform().start(() -> {
            try {
                first.grow();
            } catch (OutOfMemoryError e) {
                failure.set(e);
            }
        });
        owner.reached.await();
        Thread waiter = Thread.ofPlatform().start(first::grow);

        // The waiter cannot allocate while the first thread still might
        waiter.join(100);
        assertThat(waiter.isAlive()).isTrue();
        assertThat(first.next).isNull();

        owner.resume.countDown();
        allocator.join();
        waiter.join();
        assertThat(failure.get()).isInstanceOf(OutOfMemoryError.class);
        assertThat(first.next).isNotNull();
    }

    private static final class Owner {

        final AtomicReference<Slots> table = new AtomicReference<>(new Slots(this, 4096));
        final AtomicReference<Thread> stalls = new AtomicReference<>();
        final AtomicInteger copies = new AtomicInteger();
        final CountDownLatch reached = new CountDownLatch(1);
        final CountDownLatch resume = new CountDownLatch(1);

        volatile boolean failing;

        void stall() {
            reached.countDown();
            try {
                assertThat(resume.await(20, TimeUnit.SECONDS)).isTrue();
            } catch (InterruptedException e) {
                throw new AssertionError(e);
            }
        }

    }

    private static final class Slots extends Generation<Slots> {

        final Owner owner;
        final AtomicIntegerArray dead;

        Slots(Owner owner, int capacity) {
            this(owner, capacity, false);
        }

        Slots(Owner owner, int capacity, boolean sparse) {
            super(capacity, sparse);
            this.owner = owner;
            dead = new AtomicIntegerArray(capacity);
        }

        @Override
        protected Slots current() {
            return owner.table.get();
        }

        @Override
        protected void promote() {
            owner.table.compareAndSet(this, next);
        }

        @Override
        protected Slots create(int capacity) {
            if (owner.failing) {
                owner.failing = false;
                owner.stall();
                throw new OutOfMemoryError("test");
            }
            return new Slots(owner, capacity);
        }

        @Override
        protected int copyRange(int start, int end) {
            if (owner.stalls.compareAndSet(Thread.currentThread(), null)) {
                owner.stall();
            }
            int done = 0;
            for (int i = start; i < end; i++) {
                if (dead.compareAndSet(i, 0, 1)) {
                    done++;
                }
            }
            owner.copies.addAndGet(done);
            return done;
        }

        @Override
        protected long live() {
            return 3000;
        }

        @Override
        protected int maxCapacity() {
            return 1 << 30;
        }

    }

}
