/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.map.ints.Int2IntHashMap;
import com.cleanroommc.vectra.map.ints.Int2LongHashMap;
import com.cleanroommc.vectra.map.ints.Int2ObjHashMap;
import com.cleanroommc.vectra.map.longs.Long2IntHashMap;
import com.cleanroommc.vectra.map.longs.Long2LongHashMap;
import com.cleanroommc.vectra.map.longs.Long2ObjHashMap;
import com.cleanroommc.vectra.map.objs.Obj2IntCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2IntHashMap;
import com.cleanroommc.vectra.map.objs.Obj2LongCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2LongHashMap;
import com.cleanroommc.vectra.map.objs.Obj2ObjCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2ObjHashMap;
import com.cleanroommc.vectra.map.refs.Ref2IntHashMap;
import com.cleanroommc.vectra.map.refs.Ref2LongHashMap;
import com.cleanroommc.vectra.map.refs.Ref2ObjHashMap;
import com.cleanroommc.vectra.set.ints.IntHashSet;
import com.cleanroommc.vectra.set.longs.LongHashSet;

import org.junit.jupiter.api.Test;

import java.util.function.Consumer;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * An expected size of 0 starts on the shared unallocated table, so it must behave like the default constructor.
 */
class DeferredAllocationTest {

    private static final int COUNT = 100;

    // Identity maps only match when both hold the same key objects
    private static final Object[] REFS = new Object[COUNT];

    static {
        for (int i = 0; i < COUNT; i++) {
            REFS[i] = new Object();
        }
    }

    private static final HashStrategy<Object> EQUALS = new HashStrategy<>() {

        @Override
        public int hashCode(Object key) {
            return key.hashCode();
        }

        @Override
        public boolean equals(Object a, Object b) {
            return a.equals(b);
        }

    };

    private static <T> void check(Supplier<T> deferred, Supplier<T> eager, Consumer<T> empty, Consumer<T> fill) {
        T lazy = deferred.get();
        empty.accept(lazy);
        fill.accept(lazy);
        T filled = eager.get();
        fill.accept(filled);
        assertThat(lazy).isEqualTo(filled);
    }

    @Test
    void sets() {
        check(() -> new IntHashSet(0), IntHashSet::new, s -> assertThat(s.contains(0) || s.contains(1)).isFalse(),
                s -> {
                    for (int i = 0; i < COUNT; i++) {
                        s.add(i);
                    }
                });
        check(() -> new LongHashSet(0), LongHashSet::new, s -> assertThat(s.contains(0) || s.contains(1)).isFalse(),
                s -> {
                    for (int i = 0; i < COUNT; i++) {
                        s.add(i);
                    }
                });
    }

    @Test
    void primitiveKeyedMaps() {
        check(() -> new Int2IntHashMap(0), Int2IntHashMap::new, m -> assertThat(m.get(1)).isZero(), m -> {
            for (int i = 0; i < COUNT; i++) {
                m.put(i, i + 1);
            }
        });
        check(() -> new Int2LongHashMap(0), Int2LongHashMap::new, m -> assertThat(m.get(1)).isZero(), m -> {
            for (int i = 0; i < COUNT; i++) {
                m.put(i, i + 1L);
            }
        });
        check(() -> new Int2ObjHashMap<>(0), Int2ObjHashMap::new, m -> assertThat(m.get(1)).isNull(), m -> {
            for (int i = 0; i < COUNT; i++) {
                m.put(i, "v" + i);
            }
        });
        check(() -> new Long2IntHashMap(0), Long2IntHashMap::new, m -> assertThat(m.get(1)).isZero(), m -> {
            for (int i = 0; i < COUNT; i++) {
                m.put(i, i + 1);
            }
        });
        check(() -> new Long2LongHashMap(0), Long2LongHashMap::new, m -> assertThat(m.get(1)).isZero(), m -> {
            for (int i = 0; i < COUNT; i++) {
                m.put(i, i + 1L);
            }
        });
        check(() -> new Long2ObjHashMap<>(0), Long2ObjHashMap::new, m -> assertThat(m.get(1)).isNull(), m -> {
            for (int i = 0; i < COUNT; i++) {
                m.put(i, "v" + i);
            }
        });
    }

    @Test
    void objectKeyedMaps() {
        check(() -> new Obj2IntHashMap<>(0), Obj2IntHashMap::new, m -> assertThat(m.get("k")).isZero(), m -> {
            for (int i = 0; i < COUNT; i++) {
                m.put("k" + i, i + 1);
            }
        });
        check(() -> new Obj2LongHashMap<>(0), Obj2LongHashMap::new, m -> assertThat(m.get("k")).isZero(), m -> {
            for (int i = 0; i < COUNT; i++) {
                m.put("k" + i, i + 1L);
            }
        });
        check(() -> new Obj2ObjHashMap<>(0), Obj2ObjHashMap::new, m -> assertThat(m.get("k")).isNull(), m -> {
            for (int i = 0; i < COUNT; i++) {
                m.put("k" + i, "v" + i);
            }
        });
        check(() -> new Obj2IntCustomHashMap<>(0, EQUALS), () -> new Obj2IntCustomHashMap<>(EQUALS),
                m -> assertThat(m.get("k")).isZero(),
                m -> {
                    for (int i = 0; i < COUNT; i++) {
                        m.put("k" + i, i + 1);
                    }
                });
        check(() -> new Obj2LongCustomHashMap<>(0, EQUALS), () -> new Obj2LongCustomHashMap<>(EQUALS),
                m -> assertThat(m.get("k")).isZero(),
                m -> {
                    for (int i = 0; i < COUNT; i++) {
                        m.put("k" + i, i + 1L);
                    }
                });
        check(() -> new Obj2ObjCustomHashMap<>(0, EQUALS), () -> new Obj2ObjCustomHashMap<>(EQUALS),
                m -> assertThat(m.get("k")).isNull(),
                m -> {
                    for (int i = 0; i < COUNT; i++) {
                        m.put("k" + i, "v" + i);
                    }
                });
    }

    @Test
    void identityKeyedMaps() {
        check(() -> new Ref2IntHashMap<>(0), Ref2IntHashMap::new, m -> assertThat(m.get("k")).isZero(), m -> {
            for (int i = 0; i < COUNT; i++) {
                m.put(REFS[i], i + 1);
            }
        });
        check(() -> new Ref2LongHashMap<>(0), Ref2LongHashMap::new, m -> assertThat(m.get("k")).isZero(), m -> {
            for (int i = 0; i < COUNT; i++) {
                m.put(REFS[i], i + 1L);
            }
        });
        check(() -> new Ref2ObjHashMap<>(0), Ref2ObjHashMap::new, m -> assertThat(m.get("k")).isNull(), m -> {
            for (int i = 0; i < COUNT; i++) {
                m.put(REFS[i], "v" + i);
            }
        });
    }

}
