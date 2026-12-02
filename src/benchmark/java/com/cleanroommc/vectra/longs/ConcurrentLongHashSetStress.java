/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.longs;

import com.cleanroommc.vectra.concurrent.longs.ConcurrentLongHashSet;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Arbiter;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.ZZI_Result;
import org.openjdk.jcstress.infra.results.ZZZ_Result;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;

/**
 * Races on {@link ConcurrentLongHashSet}. Each set starts from a table of 8 slots holding 7 values, so the actors' inserts run
 * into a growth and copy.
 */
public final class ConcurrentLongHashSetStress {

    private ConcurrentLongHashSetStress() { }

    static ConcurrentLongHashSet nearlyFull() {
        ConcurrentLongHashSet set = new ConcurrentLongHashSet(1);
        for (int i = 1; i <= 7; i++) {
            set.add(i);
        }
        return set;
    }

    @JCStressTest
    @Outcome(id = { "true, false, 8", "false, true, 8" }, expect = ACCEPTABLE, desc = "One add wins")
    @State
    public static class AddSame {

        final ConcurrentLongHashSet set = nearlyFull();

        @Actor
        public void first(ZZI_Result r) {
            r.r1 = set.add(100);
        }

        @Actor
        public void second(ZZI_Result r) {
            r.r2 = set.add(100);
        }

        @Arbiter
        public void check(ZZI_Result r) {
            r.r3 = set.size();
        }

    }

    @JCStressTest
    @Outcome(id = "true, true, 8", expect = ACCEPTABLE, desc = "The copy keeps the insert and the removal")
    @State
    public static class AddAndRemove {

        final ConcurrentLongHashSet set = nearlyFull();

        @Actor
        public void first(ZZI_Result r) {
            r.r1 = set.add(100) && set.add(101);
        }

        @Actor
        public void second(ZZI_Result r) {
            r.r2 = set.removeValue(3);
        }

        @Arbiter
        public void check(ZZI_Result r) {
            r.r3 = set.contains(3) || !set.contains(100) || !set.contains(101) ? -1 : set.size();
        }

    }

    @JCStressTest
    @Outcome(id = { "true, false, false", "true, false, true", "true, true, true" }, expect = ACCEPTABLE,
            desc = "The old element stays, and the new one never disappears")
    @State
    public static class ReadThroughGrowth {

        final ConcurrentLongHashSet set = nearlyFull();

        @Actor
        public void writer() {
            set.add(100);
        }

        @Actor
        public void reader(ZZZ_Result r) {
            r.r1 = set.contains(3);
            r.r2 = set.contains(100);
            r.r3 = set.contains(100);
        }

    }

}
