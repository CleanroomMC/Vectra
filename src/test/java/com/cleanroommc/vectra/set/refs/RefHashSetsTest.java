/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.refs;

import com.cleanroommc.vectra.api.set.objs.ObjSet;
import com.cleanroommc.vectra.concurrent.refs.ConcurrentRefHashSet;
import com.cleanroommc.vectra.set.objs.ObjHashSet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.function.IntFunction;

import static com.cleanroommc.vectra.Threads.THREADS;
import static com.cleanroommc.vectra.Threads.concurrently;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RefHashSetsTest {

    /**
     * Pooled elements come in pairs of equal but distinct strings, so an equality-based set would merge them.
     */
    @ParameterizedTest
    @CsvSource({
                    "1, 8, false", "2, 64, false", "3, 1000, false", "4, 100000, false", "5, 8, true", "6, 64, true",
                    "7, 1000, true", "8, 100000, true"
            })
    void matchesIdentitySet(long seed, int range, boolean concurrent) {
        SplittableRandom random = new SplittableRandom(seed);
        ObjSet<String> set = concurrent ? new ConcurrentRefHashSet<>(1) : new RefHashSet<>(0);
        Set<String> ref = Collections.newSetFromMap(new IdentityHashMap<>());
        String[] pool = new String[range];
        for (int i = 0; i < range; i++) {
            pool[i] = new String(String.valueOf(i / 2));
        }
        for (int op = 0; op < 100_000; op++) {
            String v = pool[random.nextInt(range)];
            switch (random.nextInt(8)) {
                case 0, 1, 2 -> assertThat(set.add(v)).isEqualTo(ref.add(v));
                case 3, 4 -> assertThat(set.remove(v)).isEqualTo(ref.remove(v));
                case 5 -> assertThat(set.contains(v)).isEqualTo(ref.contains(v));
                case 6 -> {
                    if (random.nextInt(50) == 0) {
                        int mod = random.nextInt(2, 6);
                        assertThat(set.removeIf(e -> e.length() % mod == 0)).isEqualTo(ref.removeIf(e -> e.length()
                                        % mod
                                == 0));
                    }
                }
                default -> {
                    if (random.nextInt(50) == 0) {
                        int expected = set.size();
                        int seen = 0;
                        for (Iterator<String> it = set.iterator(); it.hasNext(); seen++) {
                            String e = it.next();
                            assertThat(ref.contains(e)).isTrue();
                            if ((e.hashCode() & 1) == 0) {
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
        assertThat(set.stream().count()).isEqualTo(ref.size());
        assertThat(set.toArray()).hasSize(ref.size());
        set.forEach(e -> assertThat(ref.contains(e)).isTrue());
    }

    @Test
    void addHasOneWinner() throws InterruptedException {
        ConcurrentRefHashSet<Object> set = new ConcurrentRefHashSet<>(1);
        Object[] values = new Object[20_000];
        for (int v = 0; v < values.length; v++) {
            values[v] = new Object();
        }
        boolean[][] added = new boolean[THREADS][values.length];
        concurrently(id -> {
            for (int v = 0; v < values.length; v++) {
                added[id][v] = set.add(values[v]);
            }
        });
        assertThat(set.size()).isEqualTo(values.length);
        for (int v = 0; v < values.length; v++) {
            int winners = 0;
            for (int t = 0; t < THREADS; t++) {
                winners += added[t][v] ? 1 : 0;
            }
            assertThat(winners).isEqualTo(1);
        }
    }

    @Test
    void contracts() {
        IntFunction<ObjSet<String>> sets = i -> switch (i) {
            case 0 -> ObjSet.identity();
            case 1 -> ObjSet.concurrentIdentity();
            case 2 -> ObjSet.weakIdentity();
            default -> ObjSet.concurrentWeakIdentity(4);
        };
        String a = new String("a");
        String b = new String("b");
        for (int i = 0; i < 4; i++) {
            ObjSet<String> set = sets.apply(i);
            set.add(a);
            set.add(b);
            assertThat(set.add(new String("a"))).isTrue();
            assertThat(set.remove(new String("a"))).isFalse();
            assertThat(set.size()).isEqualTo(3);
            set.removeIf(e -> e != a && e != b);
            ObjSet<String> other = sets.apply((i + 1) % 4);
            other.add(b);
            other.add(a);
            assertThat(set).isEqualTo(other).hasSameHashCodeAs(other);
            ObjSet<String> equality = new ObjHashSet<>();
            equality.add(a);
            equality.add(b);
            assertThat(set).isNotEqualTo(equality);
            assertThatThrownBy(() -> set.add(null)).isInstanceOf(NullPointerException.class);
            Iterator<String> it = set.iterator();
            it.next();
            it.remove();
            assertThatThrownBy(it::remove).isInstanceOf(IllegalStateException.class);
            assertThat(set.size()).isEqualTo(1);
            set.clear();
            assertThat(set.isEmpty()).isTrue();
        }
    }

}
