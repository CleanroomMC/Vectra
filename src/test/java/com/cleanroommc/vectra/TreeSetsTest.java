/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import com.cleanroommc.vectra.api.collection.ints.IntIterator;
import com.cleanroommc.vectra.api.set.ints.IntSortedSet;
import com.cleanroommc.vectra.api.set.longs.LongSortedSet;
import com.cleanroommc.vectra.api.set.objs.ObjSortedSet;
import com.cleanroommc.vectra.set.ints.IntHashSet;
import com.cleanroommc.vectra.set.ints.IntTreeSet;
import com.cleanroommc.vectra.set.longs.LongTreeSet;
import com.cleanroommc.vectra.set.objs.ObjTreeSet;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NavigableSet;
import java.util.NoSuchElementException;
import java.util.SplittableRandom;
import java.util.TreeSet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TreeSetsTest {

    private static int orFallback(Integer value) {
        return value == null ? -1 : value;
    }

    @Test
    void intMatchesTreeSet() {
        SplittableRandom random = new SplittableRandom(1);
        IntTreeSet set = new IntTreeSet();
        TreeSet<Integer> ref = new TreeSet<>();
        for (int op = 0; op < 80_000; op++) {
            int v = Keys.nextInt(random, 500);
            switch (random.nextInt(10)) {
                case 0, 1, 2 -> assertThat(set.add(v)).isEqualTo(ref.add(v));
                case 3, 4 -> assertThat(set.removeValue(v)).isEqualTo(ref.remove(v));
                case 5 -> {
                    assertThat(set.contains(v)).isEqualTo(ref.contains(v));
                    assertThat(set.floor(v, -1)).isEqualTo(orFallback(ref.floor(v)));
                    assertThat(set.ceiling(v, -1)).isEqualTo(orFallback(ref.ceiling(v)));
                    assertThat(set.lower(v, -1)).isEqualTo(orFallback(ref.lower(v)));
                    assertThat(set.higher(v, -1)).isEqualTo(orFallback(ref.higher(v)));
                    IntSortedSet rev = set.reversed();
                    NavigableSet<Integer> refRev = ref.descendingSet();
                    assertThat(rev.floor(v, -1)).isEqualTo(orFallback(refRev.floor(v)));
                    assertThat(rev.lower(v, -1)).isEqualTo(orFallback(refRev.lower(v)));
                }
                case 6 -> {
                    if (!ref.isEmpty()) {
                        if (random.nextBoolean()) {
                            assertThat(set.removeFirstInt()).isEqualTo(ref.pollFirst());
                        } else {
                            assertThat(set.reversed().removeFirstInt()).isEqualTo(ref.pollLast());
                        }
                    }
                }
                case 7 -> {
                    if (random.nextInt(40) == 0) {
                        int mod = random.nextInt(2, 6);
                        assertThat(set.removeIf(e -> e % mod == 0)).isEqualTo(ref.removeIf(e -> e % mod == 0));
                    }
                }
                case 8 -> {
                    if (random.nextInt(40) == 0) {
                        boolean descending = random.nextBoolean();
                        IntIterator it = descending ? set.reversed().iterator() : set.iterator();
                        Iterator<Integer> refIt = descending ? ref.descendingIterator() : ref.iterator();
                        while (it.hasNext()) {
                            int e = it.nextInt();
                            assertThat(e).isEqualTo(refIt.next());
                            if ((e & 1) == 0) {
                                it.remove();
                                refIt.remove();
                            }
                        }
                        assertThat(refIt.hasNext()).isFalse();
                    }
                }
                default -> {
                    if (random.nextInt(4000) == 0) {
                        set.clear();
                        ref.clear();
                    }
                }
            }
            assertThat(set.size()).isEqualTo(ref.size());
            if (!ref.isEmpty()) {
                assertThat(set.firstInt()).isEqualTo(ref.first());
                assertThat(set.reversed().firstInt()).isEqualTo(ref.last());
            }
        }
        assertThat(set.intStream().boxed().toList()).isEqualTo(List.copyOf(ref));
        assertThat(set.reversed().toIntArray()).isEqualTo(ref.descendingSet().stream().mapToInt(i -> i).toArray());
        assertThat(set.asSet()).isEqualTo(ref);
        assertThat(set).isEqualTo(new IntHashSet(set)).hasSameHashCodeAs(new IntHashSet(set));
        assertThat(set.reversed()).isEqualTo(set);
        assertThat(set.toString()).isEqualTo(ref.toString());
    }

    @Test
    void longAndObj() {
        SplittableRandom random = new SplittableRandom(2);
        LongTreeSet longs = new LongTreeSet((a, b) -> Long.compare(b, a));
        TreeSet<Long> longRef = new TreeSet<>(Comparator.reverseOrder());
        ObjTreeSet<String> strings = new ObjTreeSet<>();
        TreeSet<String> stringRef = new TreeSet<>();
        for (int op = 0; op < 30_000; op++) {
            long v = Keys.nextLong(random, 1000);
            String s = Long.toString(v, 5);
            if (random.nextInt(3) == 0) {
                assertThat(longs.removeValue(v)).isEqualTo(longRef.remove(v));
                assertThat(strings.remove(s)).isEqualTo(stringRef.remove(s));
            } else {
                assertThat(longs.add(v)).isEqualTo(longRef.add(v));
                assertThat(strings.add(s)).isEqualTo(stringRef.add(s));
            }
            assertThat(longs.ceiling(v, 7)).isEqualTo(longRef.ceiling(v) == null ? 7 : longRef.ceiling(v));
            assertThat(strings.lower(s)).isEqualTo(stringRef.lower(s));
            ObjSortedSet<String> rev = strings.reversed();
            assertThat(rev.higher(s)).isEqualTo(stringRef.descendingSet().higher(s));
        }
        assertThat(longs.longStream().boxed().toList()).isEqualTo(List.copyOf(longRef));
        LongSortedSet longRev = longs.reversed();
        assertThat(longRev.firstLong()).isEqualTo(longRef.last());
        List<String> seen = new ArrayList<>();
        for (String s : strings.reversed()) {
            seen.add(s);
        }
        assertThat(seen).isEqualTo(List.copyOf(stringRef.descendingSet()));
        assertThat(strings.stream().toList()).isEqualTo(List.copyOf(stringRef));
        assertThat(strings.asSet()).isEqualTo(stringRef);
        assertThat(strings.reversed().toArray()).isEqualTo(stringRef.descendingSet().toArray());
    }

    @Test
    void contracts() {
        IntTreeSet set = new IntTreeSet();
        assertThatThrownBy(set::firstInt).isInstanceOf(NoSuchElementException.class);
        assertThatThrownBy(set::removeLastInt).isInstanceOf(NoSuchElementException.class);
        assertThatThrownBy(() -> new ObjTreeSet<String>().add(null)).isInstanceOf(NullPointerException.class);
        set.addAll(3, 1, 2);
        assertThat(set.toString()).isEqualTo("[1, 2, 3]");
        assertThat(set.reversed().toString()).isEqualTo("[3, 2, 1]");
        assertThat(set.reversed().reversed()).isSameAs(set);
        assertThat(new IntTreeSet(set)).isEqualTo(set);
    }

}
