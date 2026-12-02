/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.refs;

import com.cleanroommc.vectra.concurrent.refs.ConcurrentWeakRefHashSet;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Arbiter;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.ZZI_Result;
import org.openjdk.jcstress.infra.results.ZZZ_Result;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;

/**
 * Races on {@link ConcurrentWeakRefHashSet}. Each set starts from a table of 8 slots holding 7 instances, so the actors' inserts run
 * into a growth and copy.
 */
public final class ConcurrentWeakRefHashSetStress {

    /**
     * Distinct instances of one string, so a comparison by {@code equals} would merge them. Held
     * strongly here, so the weak set keeps them.
     */
    static final String[] KEYS = new String[102];

    static {
        for (int i = 0; i < KEYS.length; i++) {
            KEYS[i] = new String("key");
        }
    }

    private ConcurrentWeakRefHashSetStress() { }

    static ConcurrentWeakRefHashSet<String> nearlyFull() {
        ConcurrentWeakRefHashSet<String> set = new ConcurrentWeakRefHashSet<>(1);
        for (int i = 1; i <= 7; i++) {
            set.add(KEYS[i]);
        }
        return set;
    }

    @JCStressTest
    @Outcome(id = { "true, false, 8", "false, true, 8" }, expect = ACCEPTABLE, desc = "One add wins")
    @State
    public static class AddSame {

        final ConcurrentWeakRefHashSet<String> set = nearlyFull();

        @Actor
        public void first(ZZI_Result r) {
            r.r1 = set.add(KEYS[100]);
        }

        @Actor
        public void second(ZZI_Result r) {
            r.r2 = set.add(KEYS[100]);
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

        final ConcurrentWeakRefHashSet<String> set = nearlyFull();

        @Actor
        public void first(ZZI_Result r) {
            r.r1 = set.add(KEYS[100]) && set.add(KEYS[101]);
        }

        @Actor
        public void second(ZZI_Result r) {
            r.r2 = set.remove(KEYS[3]);
        }

        @Arbiter
        public void check(ZZI_Result r) {
            r.r3 = set.contains(KEYS[3]) || !set.contains(KEYS[100]) || !set.contains(KEYS[101]) ? -1 : set.size();
        }

    }

    @JCStressTest
    @Outcome(id = { "true, false, false", "true, false, true", "true, true, true" }, expect = ACCEPTABLE,
            desc = "The old element stays, and the new one never disappears")
    @State
    public static class ReadThroughGrowth {

        final ConcurrentWeakRefHashSet<String> set = nearlyFull();

        @Actor
        public void writer() {
            set.add(KEYS[100]);
        }

        @Actor
        public void reader(ZZZ_Result r) {
            r.r1 = set.contains(KEYS[3]);
            r.r2 = set.contains(KEYS[100]);
            r.r3 = set.contains(KEYS[100]);
        }

    }

}
