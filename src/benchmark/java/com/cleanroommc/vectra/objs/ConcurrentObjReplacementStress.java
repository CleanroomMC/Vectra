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
import org.openjdk.jcstress.infra.results.II_Result;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;

@JCStressTest
@Outcome(id = "1, 65", expect = ACCEPTABLE, desc = "The replacement survived the resize")
@State
public class ConcurrentObjReplacementStress {

    private final ConcurrentObj2ObjHashMap<String, String> map = new ConcurrentObj2ObjHashMap<>(1);
    private final String first = new String("key");
    private final String second = new String("key");

    public ConcurrentObjReplacementStress() {
        map.put("key", "old");
        map.remove("key");
    }

    @Actor
    public void first() {
        map.putIfAbsent(first, first);
    }

    @Actor
    public void second() {
        map.putIfAbsent(second, second);
    }

    @Actor
    public void grow() {
        for (int i = 0; i < 64; i++) {
            map.put(Integer.toString(i), "value");
        }
    }

    @Arbiter
    public void check(II_Result r) {
        String winner = map.get("key");
        map.forEach((k, v) -> {
            if (k.equals("key") && k == winner && (k == first || k == second)) {
                r.r1++;
            }
        });
        r.r2 = map.size();
    }

}
