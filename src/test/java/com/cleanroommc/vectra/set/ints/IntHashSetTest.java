/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.ints;

import com.cleanroommc.vectra.Keys;
import com.cleanroommc.vectra.api.collection.ints.IntIterator;
import com.cleanroommc.vectra.api.list.ints.IntList;
import com.cleanroommc.vectra.api.set.ints.IntSet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.SplittableRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IntHashSetTest {

    @ParameterizedTest
    @CsvSource({ "1, 8", "2, 64", "3, 1000", "4, 100000", "5, 2147483647" })
    void matchesHashSet(long seed, int range) {
        SplittableRandom random = new SplittableRandom(seed);
        IntHashSet set = new IntHashSet();
        Set<Integer> ref = new HashSet<>();
        for (int op = 0; op < 100_000; op++) {
            if (op % 1000 == 999) {
                set.trimToSize();
            }
            int v = Keys.nextInt(random, range);
            switch (random.nextInt(8)) {
                case 0, 1, 2 -> assertThat(set.add(v)).isEqualTo(ref.add(v));
                case 3, 4 -> assertThat(set.removeValue(v)).isEqualTo(ref.remove(v));
                case 5 -> assertThat(set.contains(v)).isEqualTo(ref.contains(v));
                case 6 -> {
                    if (random.nextInt(50) == 0) {
                        int mod = random.nextInt(2, 6);
                        assertThat(set.removeIf(e -> e % mod == 0)).isEqualTo(ref.removeIf(e -> e % mod == 0));
                    }
                }
                default -> {
                    if (random.nextInt(50) == 0) {
                        int expected = set.size();
                        int seen = 0;
                        for (IntIterator it = set.iterator(); it.hasNext(); seen++) {
                            int e = it.nextInt();
                            assertThat(ref.contains(e)).isTrue();
                            if ((e & 1) == 0) {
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
        assertThat(set.toIntArray()).containsExactlyInAnyOrder(ref.stream().mapToInt(Integer::intValue).toArray());
    }

    @Test
    void contracts() {
        IntHashSet set = new IntHashSet(100);
        set.add(1);
        set.add(2);
        IntHashSet other = new IntHashSet();
        other.add(2);
        other.add(1);
        assertThat(set).isEqualTo(other).hasSameHashCodeAs(other);
        Set<Integer> view = set.asSet();
        assertThat(view.contains(null)).isFalse();
        assertThat(view.contains(1L)).isFalse();
        assertThat(view.remove("1")).isFalse();
        assertThatThrownBy(() -> view.add(null)).isInstanceOf(NullPointerException.class);
        Iterator<Integer> it = view.iterator();
        it.next();
        it.remove();
        assertThatThrownBy(it::remove).isInstanceOf(IllegalStateException.class);
        assertThat(set.size()).isEqualTo(1);
        set.clear();
        assertThat(set.isEmpty()).isTrue();
        assertThat(set.add(1)).isTrue();
    }

    @Test
    void bulk() {
        IntHashSet set = new IntHashSet(IntList.of(0, 1, 2, 2));
        assertThat(set.size()).isEqualTo(3);
        assertThat(set.addAll(1, 2)).isFalse();
        assertThat(set.addAll(IntList.of(3, 4))).isTrue();
        assertThat(set.containsAll(IntSet.of(0, 4))).isTrue();
        assertThat(set.containsAll(5)).isFalse();
        assertThat(new IntHashSet(set)).isEqualTo(set);
    }

    @Test
    void unmodifiable() {
        IntSet set = IntSet.of(0, 1, 2);
        assertThat(set).isEqualTo(new IntHashSet(set)).hasSameHashCodeAs(new IntHashSet(set));
        assertThat(IntSet.copyOf(IntList.of(1, 1, 2)).size()).isEqualTo(2);
        assertThat(IntSet.copyOf(set)).isSameAs(set);
        assertThatThrownBy(() -> IntSet.of(1, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> set.add(3)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> set.addAll()).isInstanceOf(UnsupportedOperationException.class);
        Iterator<Integer> it = set.asSet().iterator();
        it.next();
        assertThatThrownBy(it::remove).isInstanceOf(UnsupportedOperationException.class);
    }

}
