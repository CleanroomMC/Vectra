/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.objs;

import com.cleanroommc.vectra.api.set.objs.ObjSet;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentObjHashSet;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentWeakObjHashSet;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Arbiter;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;

/**
 * Races on {@code addOrGet}. Each set starts from a table of 8 slots holding 7 keys, so the actors' inserts run into
 * a growth and copy. The actors intern equal keys that are different instances.
 */
public final class ConcurrentObjHashSetStress {

    /**
     * Held strongly here, so the weak set keeps them.
     */
    static final String[] KEYS = { "key1", "key2", "key3", "key4", "key5", "key6", "key7" };

    private ConcurrentObjHashSetStress() { }

    static <S extends ObjSet<String>> S nearlyFull(S set) {
        for (String key : KEYS) {
            set.add(key);
        }
        return set;
    }

    @JCStressTest
    @Outcome(id = "1, 8", expect = ACCEPTABLE, desc = "Both actors get the instance the set holds")
    @State
    public static class AddOrGet {

        final ConcurrentObjHashSet<String> set = nearlyFull(new ConcurrentObjHashSet<>(1));

        String first;
        String second;

        @Actor
        public void first() {
            first = set.addOrGet(new String("key100"));
        }

        @Actor
        public void second() {
            second = set.addOrGet(new String("key100"));
        }

        @Arbiter
        public void check(II_Result r) {
            r.r1 = first == second && set.addOrGet(new String("key100")) == first ? 1 : 0;
            r.r2 = set.size();
        }

    }

    @JCStressTest
    @Outcome(id = "1, 8", expect = ACCEPTABLE, desc = "Both actors get the instance the set holds")
    @State
    public static class WeakAddOrGet {

        final ConcurrentWeakObjHashSet<String> set = nearlyFull(new ConcurrentWeakObjHashSet<>(1));

        String first;
        String second;

        @Actor
        public void first() {
            first = set.addOrGet(new String("key100"));
        }

        @Actor
        public void second() {
            second = set.addOrGet(new String("key100"));
        }

        @Arbiter
        public void check(II_Result r) {
            r.r1 = first == second && set.addOrGet(new String("key100")) == first ? 1 : 0;
            r.r2 = set.size();
        }

    }

}
