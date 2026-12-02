/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.multimap.ints.Int2IntListMultimap;
import com.cleanroommc.vectra.multimap.ints.Int2IntSetMultimap;
import com.cleanroommc.vectra.multimap.longs.Long2ObjListMultimap;
import com.cleanroommc.vectra.multimap.objs.Obj2ObjSetMultimap;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MultimapsTest {

    private static Map<Integer, List<Integer>> snapshot(Int2IntListMultimap map) {
        Map<Integer, List<Integer>> out = new HashMap<>();
        map.forEach((k, v) -> out.computeIfAbsent(k, x -> new ArrayList<>()).add(v));
        return out;
    }

    private static <C extends Collection<Integer>> void run(long seed, Supplier<C> bucket, boolean list) {
        SplittableRandom random = new SplittableRandom(seed);
        Map<Integer, C> ref = new HashMap<>();
        int[] refSize = { 0 };
        var map = list ? new Int2IntListMultimap() : null;
        var set = list ? null : new Int2IntSetMultimap(0);
        for (int op = 0; op < 40_000; op++) {
            int k = random.nextInt(50);
            int v = random.nextInt(8);
            C values = ref.get(k);
            switch (random.nextInt(8)) {
                case 0, 1, 2 -> {
                    boolean changed = ref.computeIfAbsent(k, x -> bucket.get()).add(v);
                    refSize[0] += changed ? 1 : 0;
                    assertThat(list ? map.put(k, v) : set.put(k, v)).isEqualTo(changed);
                }
                case 3, 4 -> {
                    boolean changed = values != null && values.remove((Integer) v);
                    if (changed) {
                        refSize[0]--;
                        if (values.isEmpty()) {
                            ref.remove(k);
                        }
                    }
                    assertThat(list ? map.remove(k, v) : set.remove(k, v)).isEqualTo(changed);
                }
                case 5 -> {
                    if (random.nextInt(10) == 0) {
                        int count = values == null ? 0 : values.size();
                        ref.remove(k);
                        refSize[0] -= count;
                        assertThat(list ? map.removeAll(k) : set.removeAll(k)).isEqualTo(count);
                    }
                }
                case 6 -> {
                    if (random.nextInt(200) == 0) {
                        int mod = random.nextInt(2, 5);
                        boolean changed = false;
                        for (var it = ref.entrySet().iterator(); it.hasNext();) {
                            var e = it.next();
                            int before = e.getValue().size();
                            changed |= e.getValue().removeIf(x -> (e.getKey() + x) % mod == 0);
                            refSize[0] -= before - e.getValue().size();
                            if (e.getValue().isEmpty()) {
                                it.remove();
                            }
                        }
                        assertThat(list
                                        ? map.removeIf((a, b) -> (a + b) % mod == 0)
                                        : set.removeIf((a, b) -> (a + b) % mod == 0)).isEqualTo(changed);
                    }
                }
                default -> {
                    IntCollection view = list ? map.get(k) : set.get(k);
                    assertThat(view.size()).isEqualTo(values == null ? 0 : values.size());
                    assertThat(view.contains(v)).isEqualTo(values != null && values.contains(v));
                    assertThat(list ? map.containsEntry(k, v) : set.containsEntry(k, v)).isEqualTo(values != null
                                    && values.contains(v));
                    if (list && values != null) {
                        assertThat(view.intStream().boxed().toList()).isEqualTo(values);
                    }
                }
            }
            assertThat(list ? map.size() : set.size()).isEqualTo(refSize[0]);
            assertThat(list ? map.keyCount() : set.keyCount()).isEqualTo(ref.size());
        }
        assertThat((list ? map.keyStream() : set.keyStream())
                        .boxed()
                        .toList()).containsExactlyInAnyOrderElementsOf(ref.keySet());
        if (list) {
            assertThat(snapshot(map)).isEqualTo(ref);
        } else {
            for (Map.Entry<Integer, C> e : ref.entrySet()) {
                assertThat(set.get(e.getKey())
                                .intStream()
                                .boxed()
                                .toList()).containsExactlyInAnyOrderElementsOf(e.getValue());
            }
        }
    }

    @Test
    void listMatchesReference() {
        run(1, ArrayList::new, true);
    }

    @Test
    void setMatchesReference() {
        run(2, HashSet::new, false);
    }

    @Test
    void viewsAreLiveAndReadOnly() {
        Int2IntListMultimap map = new Int2IntListMultimap();
        IntCollection view = map.get(1);
        assertThat(view.isEmpty()).isTrue();
        map.put(1, 5);
        map.put(1, 5);
        map.put(1, 6);
        assertThat(view.toIntArray()).containsExactly(5, 5, 6);
        assertThat(view.toString()).isEqualTo("[5, 5, 6]");
        assertThat(map.count(1)).isEqualTo(3);
        assertThatThrownBy(() -> view.add(1)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> view.iterator().remove()).isInstanceOf(UnsupportedOperationException.class);
        map.removeAll(1);
        assertThat(view.isEmpty()).isTrue();
        assertThat(map.containsKey(1)).isFalse();

        Int2IntListMultimap other = new Int2IntListMultimap();
        map.put(2, 1);
        other.put(2, 1);
        assertThat(map).isEqualTo(other).hasSameHashCodeAs(other);
        assertThat(map.toString()).isEqualTo("{2=[1]}");
    }

    @Test
    void objAndLongPairs() {
        Obj2ObjSetMultimap<String, String> tags = new Obj2ObjSetMultimap<>();
        assertThat(tags.put("a", "x")).isTrue();
        assertThat(tags.put("a", "x")).isFalse();
        tags.put("a", "y");
        tags.put("b", "x");
        ObjCollection<String> view = tags.get("a");
        assertThat(view.stream().toList()).containsExactlyInAnyOrder("x", "y");
        assertThat(tags.size()).isEqualTo(3);
        assertThat(tags.forEachWhile((k, v) -> !k.equals("b"))).isFalse();
        assertThatThrownBy(() -> tags.put("c", null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> view.remove("x")).isInstanceOf(UnsupportedOperationException.class);

        Long2ObjListMultimap<String> events = new Long2ObjListMultimap<>();
        events.put(0, "a");
        events.put(0, "b");
        events.put(1L << 40, "c");
        assertThat(events.get(0).stream().toList()).containsExactly("a", "b");
        assertThat(events.remove(0, "a")).isTrue();
        assertThat(events.size()).isEqualTo(2);
        events.clear();
        assertThat(events.isEmpty()).isTrue();
        assertThat(events.keyCount()).isZero();
    }

}
