/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.objs;

import com.cleanroommc.vectra.concurrent.objs.ConcurrentObj2ObjHashMap;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Arbiter;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.III_Result;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;

@JCStressTest
@Outcome(id = { "1, 0, 2", "0, 1, 2" }, expect = ACCEPTABLE, desc = "Each key owns one slot")
@State
public class ConcurrentObjSlotReuseStress {

    private final ConcurrentObj2ObjHashMap<String, Integer> map = new ConcurrentObj2ObjHashMap<>();

    public ConcurrentObjSlotReuseStress() {
        // All three strings share a hash.
        map.put("AaAa", 0);
        map.remove("AaAa");
    }

    @Actor
    public void first(III_Result r) {
        r.r1 = map.putIfAbsent("BBBB", 1) == null ? 1 : 0;
    }

    @Actor
    public void second(III_Result r) {
        r.r2 = map.putIfAbsent(new String("BBBB"), 1) == null ? 1 : 0;
    }

    @Actor
    public void collide() {
        map.put("AaBB", 2);
    }

    @Arbiter
    public void check(III_Result r) {
        if (map.getOrDefault("BBBB", 0) == 1 && map.getOrDefault("AaBB", 0) == 2 && !map.containsKey("AaAa")) {
            r.r3 = map.size();
        }
    }

}
