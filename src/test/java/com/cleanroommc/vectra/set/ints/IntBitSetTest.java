/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.ints;

import com.cleanroommc.vectra.api.collection.ints.IntIterator;
import com.cleanroommc.vectra.api.set.ints.IntSet;

import org.junit.jupiter.api.Test;

import java.util.BitSet;
import java.util.NoSuchElementException;
import java.util.SplittableRandom;
import java.util.TreeSet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IntBitSetTest {

    @Test
    void matchesBitSet() {
        SplittableRandom random = new SplittableRandom(1);
        IntBitSet set = new IntBitSet();
        BitSet ref = new BitSet();
        for (int op = 0; op < 100_000; op++) {
            int v = random.nextInt(random.nextInt(50) == 0 ? 50_000 : random.nextBoolean() ? 100 : 3000);
            switch (random.nextInt(10)) {
                case 0, 1, 2 -> {
                    assertThat(set.add(v)).isEqualTo(!ref.get(v));
                    ref.set(v);
                }
                case 3, 4 -> {
                    assertThat(set.removeValue(v)).isEqualTo(ref.get(v));
                    ref.clear(v);
                }
                case 5 -> {
                    assertThat(set.contains(v)).isEqualTo(ref.get(v));
                    assertThat(set.nextSetBit(v)).isEqualTo(ref.nextSetBit(v));
                    assertThat(set.nextClearBit(v)).isEqualTo(ref.nextClearBit(v));
                    assertThat(set.previousSetBit(v)).isEqualTo(ref.previousSetBit(v));
                }
                case 6 -> {
                    if (random.nextInt(100) == 0) {
                        int mod = random.nextInt(2, 7);
                        boolean changed = set.removeIf(e -> e % mod == 0);
                        boolean refChanged = false;
                        for (int i = ref.nextSetBit(0); i >= 0; i = ref.nextSetBit(i + 1)) {
                            if (i % mod == 0) {
                                ref.clear(i);
                                refChanged = true;
                            }
                        }
                        assertThat(changed).isEqualTo(refChanged);
                    }
                }
                case 7 -> {
                    if (random.nextInt(100) == 0) {
                        IntBitSet other = new IntBitSet();
                        BitSet otherRef = new BitSet();
                        for (int i = 0; i < 200; i++) {
                            int x = random.nextInt(4000);
                            other.add(x);
                            otherRef.set(x);
                        }
                        assertThat(set.intersects(other)).isEqualTo(ref.intersects(otherRef));
                        switch (random.nextInt(3)) {
                            case 0 -> {
                                set.addAll(other);
                                ref.or(otherRef);
                            }
                            case 1 -> {
                                set.removeAll(other);
                                ref.andNot(otherRef);
                            }
                            default -> {
                                set.retainAll(other);
                                ref.and(otherRef);
                            }
                        }
                    }
                }
                case 8 -> {
                    if (random.nextInt(200) == 0) {
                        set.trimToSize();
                    }
                }
                default -> {
                    if (random.nextInt(1000) == 0) {
                        set.clear();
                        ref.clear();
                    }
                }
            }
            assertThat(set.size()).isEqualTo(ref.cardinality());
        }
        assertThat(set.toIntArray()).isEqualTo(ref.stream().toArray());
        assertThat(set.intStream().toArray()).isEqualTo(ref.stream().toArray());
        TreeSet<Integer> boxed = new TreeSet<>();
        ref.stream().forEach(boxed::add);
        assertThat(set.asSet()).isEqualTo(boxed);
        assertThat(set).isEqualTo(new IntHashSet(set)).hasSameHashCodeAs(new IntHashSet(set));
    }

    @Test
    void contracts() {
        IntBitSet set = new IntBitSet(10);
        assertThatThrownBy(() -> set.add(-1)).isInstanceOf(IllegalArgumentException.class);
        assertThat(set.contains(-1)).isFalse();
        assertThat(set.removeValue(-5)).isFalse();
        set.addAll(3, 64, 1000);
        assertThat(set.nextSetBit(-4)).isEqualTo(3);
        assertThat(set.previousSetBit(999)).isEqualTo(64);
        assertThat(set.previousSetBit(5000)).isEqualTo(1000);
        assertThat(set.nextClearBit(64)).isEqualTo(65);
        assertThat(set.toString()).isEqualTo("[3, 64, 1000]");
        IntIterator it = set.iterator();
        it.nextInt();
        it.remove();
        assertThat(it.nextInt()).isEqualTo(64);
        assertThat(set).isEqualTo(IntSet.of(64, 1000));
    }

    @Test
    void traversalsEndAtTheLargestInt() {
        // One test builds the set, since it needs 256 MiB
        IntBitSet set = new IntBitSet();
        set.addAll(5, Integer.MAX_VALUE);
        IntIterator it = set.iterator();
        assertThat(it.nextInt()).isEqualTo(5);
        assertThat(it.nextInt()).isEqualTo(Integer.MAX_VALUE);
        assertThat(it.hasNext()).isFalse();
        assertThatThrownBy(it::nextInt).isInstanceOf(NoSuchElementException.class);
        assertThat(set.intStream().limit(4).toArray()).containsExactly(5, Integer.MAX_VALUE);
        assertThat(set.toIntArray()).containsExactly(5, Integer.MAX_VALUE);
        assertThat(set.asSet()).containsExactly(5, Integer.MAX_VALUE);
        assertThat(set.nextSetBit(6)).isEqualTo(Integer.MAX_VALUE);
        assertThat(set.previousSetBit(Integer.MAX_VALUE - 1)).isEqualTo(5);
        assertThat(set.nextClearBit(5)).isEqualTo(6);
        assertThat(set.nextClearBit(Integer.MAX_VALUE)).isEqualTo(-1);
        it.remove();
        assertThat(set.toIntArray()).containsExactly(5);
        assertThat(set.nextClearBit(Integer.MAX_VALUE)).isEqualTo(Integer.MAX_VALUE);
    }

    @Test
    void staysCorrectAfterALargeValueLeaves() {
        IntBitSet set = new IntBitSet();
        IntBitSet other = new IntBitSet();
        for (int i = 0; i < 4096; i += 2) {
            set.add(i);
            other.add(i + 1);
        }
        for (int high : new int[] { 100_000, 70_000, 4096, 200_000 }) {
            set.add(high);
            other.add(high);
            assertThat(set.intersects(other)).isTrue();
            set.removeValue(high);
            assertThat(set.intersects(other)).isFalse();
            assertThat(set.nextSetBit(4095)).isEqualTo(-1);
            assertThat(set.previousSetBit(Integer.MAX_VALUE)).isEqualTo(4094);
            assertThat(set.nextClearBit(4094)).isEqualTo(4095);
            assertThat(set.toIntArray()).hasSize(2048).endsWith(4094);
            set.add(high + 64);
            assertThat(set.contains(high + 64)).isTrue();
            assertThat(set.toIntArray()).hasSize(2049).endsWith(high + 64);
            set.removeValue(high + 64);
            other.removeValue(high);
        }
    }

}
