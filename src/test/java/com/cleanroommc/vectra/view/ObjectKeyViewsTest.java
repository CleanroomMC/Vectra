/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view;

import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.map.objs.Obj2IntMap;
import com.cleanroommc.vectra.api.map.objs.Obj2LongMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.api.set.objs.ObjSet;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * JDK views of object-keyed collections match keys the way the collection behind them does.
 */
@SuppressWarnings({ "unchecked", "SuspiciousMethodCalls" })
class ObjectKeyViewsTest {

    private static final HashStrategy<String> IGNORE_CASE = new HashStrategy<>() {

        @Override
        public int hashCode(String key) {
            return key.toLowerCase().hashCode();
        }

        @Override
        public boolean equals(String a, String b) {
            return a.equalsIgnoreCase(b);
        }

    };

    static Stream<View> views() {
        return Stream.of(ints("hash", Keys.EQUALS, Obj2IntMap::create), ints("linked", Keys.EQUALS, Obj2IntMap::linked),
                ints("tree", Keys.EQUALS, Obj2IntMap::tree), ints("custom", Keys.IGNORE_CASE,
                        () -> Obj2IntMap.custom(IGNORE_CASE)),
                ints("concurrent", Keys.EQUALS, Obj2IntMap::concurrent), ints("weak", Keys.EQUALS, Obj2IntMap::weak),
                ints("concurrentWeak", Keys.EQUALS, Obj2IntMap::concurrentWeak), ints("identity", Keys.IDENTITY,
                        Obj2IntMap::identity),
                ints("concurrentIdentity", Keys.IDENTITY, Obj2IntMap::concurrentIdentity), ints("weakIdentity",
                        Keys.IDENTITY, Obj2IntMap::weakIdentity),
                ints("concurrentWeakIdentity", Keys.IDENTITY, Obj2IntMap::concurrentWeakIdentity), longs("hash",
                        Keys.EQUALS, Obj2LongMap::create),
                longs("linked", Keys.EQUALS, Obj2LongMap::linked), longs("tree", Keys.EQUALS, Obj2LongMap::tree), longs(
                        "custom", Keys.IGNORE_CASE, () -> Obj2LongMap.custom(IGNORE_CASE)),
                longs("concurrent", Keys.EQUALS, Obj2LongMap::concurrent), longs("weak", Keys.EQUALS,
                        Obj2LongMap::weak),
                longs("concurrentWeak", Keys.EQUALS, Obj2LongMap::concurrentWeak), longs("identity", Keys.IDENTITY,
                        Obj2LongMap::identity),
                longs("concurrentIdentity", Keys.IDENTITY, Obj2LongMap::concurrentIdentity), longs("weakIdentity",
                        Keys.IDENTITY, Obj2LongMap::weakIdentity),
                longs("concurrentWeakIdentity", Keys.IDENTITY, Obj2LongMap::concurrentWeakIdentity), objs("hash",
                        Keys.EQUALS, Obj2ObjMap::create),
                objs("linked", Keys.EQUALS, Obj2ObjMap::linked), objs("tree", Keys.EQUALS, Obj2ObjMap::tree), objs(
                        "custom", Keys.IGNORE_CASE, () -> Obj2ObjMap.custom(IGNORE_CASE)),
                objs("concurrent", Keys.EQUALS, Obj2ObjMap::concurrent), objs("weak", Keys.EQUALS, Obj2ObjMap::weak),
                objs("concurrentWeak", Keys.EQUALS, Obj2ObjMap::concurrentWeak), objs("identity", Keys.IDENTITY,
                        Obj2ObjMap::identity),
                objs("concurrentIdentity", Keys.IDENTITY, Obj2ObjMap::concurrentIdentity), objs("weakIdentity",
                        Keys.IDENTITY, Obj2ObjMap::weakIdentity),
                objs("concurrentWeakIdentity", Keys.IDENTITY, Obj2ObjMap::concurrentWeakIdentity));
    }

    /**
     * The stored instance, an equal one, and one that differs in case.
     */
    static List<String> probes(String stored) {
        return List.of(stored, new String(stored), stored.toUpperCase());
    }

    static Stream<ObjSet<String>> identitySets() {
        return Stream.of(ObjSet.identity(), ObjSet.concurrentIdentity(), ObjSet.weakIdentity(),
                ObjSet.concurrentWeakIdentity());
    }

    private static View ints(String name, Keys keys, Supplier<? extends Obj2IntMap<String>> map) {
        return new View("Obj2Int " + name, keys, () -> (Map<String, Object>) (Map<?, ?>) map.get().asMap(), 1, 2);
    }

    private static View longs(String name, Keys keys, Supplier<? extends Obj2LongMap<String>> map) {
        return new View("Obj2Long " + name, keys, () -> (Map<String, Object>) (Map<?, ?>) map.get().asMap(), 1L, 2L);
    }

    private static View objs(String name, Keys keys, Supplier<? extends Obj2ObjMap<String, Object>> map) {
        return new View("Obj2Obj " + name, keys, () -> map.get().asMap(), "one", "two");
    }

    @ParameterizedTest
    @MethodSource("views")
    void entriesMatchOnKeyAndValue(View v) {
        String a = new String("a");
        String b = new String("b");
        for (String probe : probes(a)) {
            boolean match = v.keys.match(a, probe);
            Map<String, Object> view = v.filled(a, b);
            assertThat(view.containsKey(probe)).isEqualTo(match);
            assertThat(view.entrySet().contains(Map.entry(probe, v.one))).isEqualTo(match);
            assertThat(view.entrySet().contains(Map.entry(probe, v.two))).isFalse();
            assertThat(view.entrySet().contains(probe)).isFalse();

            assertThat(view.entrySet().remove(Map.entry(probe, v.two))).isFalse();
            assertThat(view.remove(probe, v.two)).isFalse();
            assertThat(view).hasSize(2);
            assertThat(view.entrySet().remove(Map.entry(probe, v.one))).isEqualTo(match);
            assertThat(view).hasSize(match ? 1 : 2);

            view = v.filled(a, b);
            assertThat(view.remove(probe, v.one)).isEqualTo(match);
            assertThat(view).hasSize(match ? 1 : 2);
        }
    }

    @ParameterizedTest
    @MethodSource("views")
    void keysMatchLikeTheMap(View v) {
        String a = new String("a");
        String b = new String("b");
        for (String probe : probes(a)) {
            boolean match = v.keys.match(a, probe);
            Map<String, Object> view = v.filled(a, b);
            assertThat(view.keySet().contains(probe)).isEqualTo(match);
            assertThat(view.keySet().remove(probe)).isEqualTo(match);
            assertThat(view.keySet().remove(null)).isFalse();
            assertThat(view).hasSize(match ? 1 : 2);
        }
    }

    @ParameterizedTest
    @MethodSource("views")
    void bulkOperationsMatchLikeTheMap(View v) {
        String a = new String("a");
        String b = new String("b");
        for (String probe : probes(a)) {
            boolean match = v.keys.match(a, probe);

            // Arguments both smaller and larger than the view
            for (List<String> others : List.of(List.of(probe), List.of(probe, "x", "y", "z"))) {
                Map<String, Object> view = v.filled(a, b);
                assertThat(view.keySet().removeAll(others)).isEqualTo(match);
                assertThat(view).hasSize(match ? 1 : 2);

                List<Map.Entry<String, Object>> entries = others.stream().map(k -> Map.entry(k, v.one)).toList();
                view = v.filled(a, b);
                assertThat(view.entrySet().removeAll(entries)).isEqualTo(match);
                assertThat(view).hasSize(match ? 1 : 2);

                view = v.filled(a, b);
                assertThat(view.entrySet().containsAll(entries)).isEqualTo(match && others.size() == 1);
            }

            // A comparator-free retainAll asks its argument, so only the other rules go through the view
            Map<String, Object> view = v.filled(a, b);
            assertThat(view.keySet().retainAll(Set.of(probe))).isTrue();
            assertThat(view).hasSize(match ? 1 : 0);

            view = v.filled(a, b);
            assertThat(view.entrySet().retainAll(Set.of(Map.entry(probe, v.one)))).isTrue();
            assertThat(view).hasSize(match ? 1 : 0);

            view = v.filled(a, b);
            view.entrySet().retainAll(Set.of(Map.entry(probe, v.two)));
            assertThat(view).isEmpty();
        }
    }

    @ParameterizedTest
    @MethodSource("views")
    void viewsTakeThemselvesAsArguments(View v) {
        Map<String, Object> view = v.filled("a", "b");
        assertThat(view.keySet().retainAll(view.keySet())).isFalse();
        assertThat(view.entrySet().retainAll(view.entrySet())).isFalse();
        assertThat(view).hasSize(2);
        assertThat(view.keySet()).isEqualTo(view.keySet()).hasSameHashCodeAs(view.keySet());
        assertThat(view.entrySet()).isEqualTo(view.entrySet()).hasSameHashCodeAs(view.entrySet());
        assertThat(view.keySet().removeAll(view.keySet())).isTrue();
        assertThat(view).isEmpty();
        view = v.filled("a", "b");
        assertThat(view.entrySet().removeAll(view.entrySet())).isTrue();
        assertThat(view).isEmpty();
    }

    @ParameterizedTest
    @MethodSource("identitySets")
    void identitySetsMatchByIdentity(ObjSet<String> set) {
        String a = new String("a");
        String b = new String("b");
        set.add(a);
        set.add(b);
        Set<String> view = set.asSet();
        assertThat(view.removeAll(List.of(new String("a")))).isFalse();
        assertThat(view.removeAll(List.of(new String("a"), "x", "y", "z"))).isFalse();
        assertThat(view.retainAll(Set.of(a, b))).isFalse();
        assertThat(view.removeAll(List.of(a, "x", "y", "z"))).isTrue();
        assertThat(view).hasSize(1);
        assertThat(view.retainAll(Set.of(new String("b")))).isTrue();
        assertThat(view).isEmpty();
    }

    enum Keys {

        EQUALS,
        IDENTITY,
        IGNORE_CASE;

        boolean match(String a, String b) {
            return switch (this) {
                case EQUALS -> a.equals(b);
                case IDENTITY -> a == b;
                case IGNORE_CASE -> a.equalsIgnoreCase(b);
            };
        }

    }

    /**
     * A view with the values 1 and 2 for its first two keys, and the rule its keys compare by.
     */
    record View(String name, Keys keys, Supplier<Map<String, Object>> create, Object one, Object two) {

        @Override
        public String toString() {
            return name;
        }

        Map<String, Object> filled(String first, String second) {
            Map<String, Object> view = create.get();
            view.put(first, one);
            view.put(second, two);
            return view;
        }

    }

}
