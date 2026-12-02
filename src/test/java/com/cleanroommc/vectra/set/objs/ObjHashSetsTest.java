/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.objs;

import com.cleanroommc.vectra.Keys;
import com.cleanroommc.vectra.api.set.objs.ObjSet;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentObjHashSet;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentWeakObjHashSet;
import com.cleanroommc.vectra.text.PrefixArraySet;
import com.cleanroommc.vectra.text.SuffixGramSet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.function.IntFunction;

import static com.cleanroommc.vectra.Threads.THREADS;
import static com.cleanroommc.vectra.Threads.concurrently;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ObjHashSetsTest {

    /**
     * Elements come from a pool of {@link Keys.Collider} instances, each equal to another pooled instance.
     */
    @ParameterizedTest
    @CsvSource({
                    "1, 8, false", "2, 64, false", "3, 1000, false", "4, 100000, false", "5, 8, true", "6, 64, true",
                    "7, 1000, true", "8, 100000, true"
            })
    void matchesHashSet(long seed, int range, boolean concurrent) {
        SplittableRandom random = new SplittableRandom(seed);
        ObjSet<Keys.Collider> set = concurrent ? new ConcurrentObjHashSet<>(1) : new ObjHashSet<>(0);
        Set<Keys.Collider> ref = new HashSet<>();
        Keys.Collider[] pool = new Keys.Collider[range];
        for (int i = 0; i < range; i++) {
            pool[i] = new Keys.Collider(i / 2, 1);
        }
        for (int op = 0; op < 100_000; op++) {
            Keys.Collider v = pool[random.nextInt(range)];
            switch (random.nextInt(8)) {
                case 0, 1, 2 -> assertThat(set.add(v)).isEqualTo(ref.add(v));
                case 3, 4 -> assertThat(set.remove(v)).isEqualTo(ref.remove(v));
                case 5 -> assertThat(set.contains(v)).isEqualTo(ref.contains(v));
                case 6 -> {
                    if (random.nextInt(50) == 0) {
                        int mod = random.nextInt(2, 6);
                        assertThat(set.removeIf(e -> e.id() % mod == 0)).isEqualTo(ref.removeIf(e -> e.id() % mod
                                == 0));
                    }
                }
                default -> {
                    if (random.nextInt(50) == 0) {
                        int expected = set.size();
                        int seen = 0;
                        for (Iterator<Keys.Collider> it = set.iterator(); it.hasNext(); seen++) {
                            Keys.Collider e = it.next();
                            assertThat(ref.contains(e)).isTrue();
                            if ((e.id() & 1) == 0) {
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
        assertThat(set.asSet()).isEqualTo(ref);
        assertThat(set.hashCode()).isEqualTo(ref.hashCode());
        assertThat(set.stream().count()).isEqualTo(ref.size());
        assertThat(set.toArray()).containsExactlyInAnyOrder(ref.toArray());
    }

    @Test
    void addHasOneWinner() throws InterruptedException {
        ConcurrentObjHashSet<String> set = new ConcurrentObjHashSet<>(1);
        int values = 20_000;
        boolean[][] added = new boolean[THREADS][values];
        concurrently(id -> {
            for (int v = 0; v < values; v++) {
                added[id][v] = set.add(String.valueOf(v));
            }
        });
        assertThat(set.size()).isEqualTo(values);
        for (int v = 0; v < values; v++) {
            int winners = 0;
            for (int t = 0; t < THREADS; t++) {
                winners += added[t][v] ? 1 : 0;
            }
            assertThat(winners).isEqualTo(1);
        }
    }

    @Test
    void addOrGetInterns() {
        List<ObjSet<String>> sets = List.of(new ObjHashSet<>(), ObjSet.linked(), ObjSet.<String>linked().reversed(),
                ObjSet.tree(), ObjSet.<String>tree().reversed(), ObjSet.concurrent(), ObjSet.weak(),
                ObjSet.concurrentWeak(), new PrefixArraySet(), new SuffixGramSet());
        for (ObjSet<String> set : sets) {
            String stone = new String("stone");
            String dirt = new String("dirt");
            assertThat(set.addOrGet(stone)).isSameAs(stone);
            assertThat(set.addOrGet(new String("stone"))).isSameAs(stone);
            assertThat(set.addOrGet(dirt)).isSameAs(dirt);
            assertThat(set.size()).isEqualTo(2);
            assertThat(set.contains("dirt")).isTrue();
            assertThatThrownBy(() -> set.addOrGet(null)).isInstanceOf(NullPointerException.class);
        }
        for (ObjSet<String> set : List.of(ObjSet.<String>identity(), ObjSet.<String>concurrentIdentity())) {
            String a = new String("a");
            String b = new String("a");
            assertThat(set.addOrGet(a)).isSameAs(a);
            assertThat(set.addOrGet(b)).isSameAs(b);
            assertThat(set.addOrGet(a)).isSameAs(a);
            assertThat(set.size()).isEqualTo(2);
        }
        assertThatThrownBy(() -> ObjSet.of("a").addOrGet("a")).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void addOrGetGivesEveryThreadOneInstance() throws InterruptedException {
        for (ObjSet<String> set : List.of(new ConcurrentObjHashSet<String>(1),
                new ConcurrentWeakObjHashSet<String>(1))) {
            int values = 20_000;
            String[][] got = new String[THREADS][values];
            concurrently(id -> {
                for (int v = 0; v < values; v++) {
                    got[id][v] = set.addOrGet(String.valueOf(v));
                }
            });
            assertThat(set.size()).isEqualTo(values);
            for (int v = 0; v < values; v++) {
                for (int t = 1; t < THREADS; t++) {
                    assertThat(got[t][v]).isSameAs(got[0][v]);
                }
            }
        }
    }

    @Test
    void contracts() {
        IntFunction<ObjSet<String>> sets = i -> switch (i) {
            case 0 -> new ObjHashSet<>();
            case 1 -> ObjSet.concurrent();
            case 2 -> ObjSet.weak();
            default -> ObjSet.concurrentWeak(4);
        };
        for (int i = 0; i < 4; i++) {
            ObjSet<String> set = sets.apply(i);
            set.add("a");
            set.add("b");
            ObjSet<String> other = sets.apply((i + 1) % 4);
            other.add("b");
            other.add("a");
            assertThat(set).isEqualTo(other).hasSameHashCodeAs(other);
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
