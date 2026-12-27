/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.api.multimap.ints.Int2BooleanMultimap;
import com.cleanroommc.vectra.api.multimap.ints.Int2IntMultimap;
import com.cleanroommc.vectra.api.multimap.objs.Obj2ObjMultimap;
import com.cleanroommc.vectra.api.set.objs.ObjOrderedSet;
import com.cleanroommc.vectra.api.set.objs.ObjSet;
import com.cleanroommc.vectra.api.trait.CustomKeyed;
import com.cleanroommc.vectra.api.trait.IdentityKeyed;
import com.cleanroommc.vectra.api.trait.Reversible;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class TraitsTest {

    private static Class<?> objectMap(String family, String value, String shape) throws ClassNotFoundException {
        return Class.forName("com.cleanroommc.vectra.api." + family + ".objs.Obj2" + value + shape);
    }

    /**
     * Returns {@code source} and every unmodifiable copy of it, including reversed ones.
     */
    private static List<Object> withCopies(Object source, String value) throws ClassNotFoundException,
            IllegalAccessException, InvocationTargetException, NoSuchMethodException {
        Class<?> map = objectMap("map", value, "Map");
        List<Class<?>> targets = new ArrayList<>(List.of(map, objectMap("map", value, "OrderedMap")));
        if (!value.equals("Boolean")) {
            targets.add(objectMap("bimap", value, "BiMap"));
        }
        List<Object> out = new ArrayList<>(List.of(source));
        for (Class<?> target : targets) {
            Method copyOf = target.getMethod("copyOf", map);
            Object copy = copyOf.invoke(null, source);
            out.add(copy);
            if (copy instanceof Reversible<?> reversible) {
                out.add(reversible.reversed());
            }
        }
        return out;
    }

    @Test
    void multimapCopiesKeepTheirGroupKindEvenWhenEmpty() {
        Int2IntMultimap set = Int2IntMultimap.set();
        assertThat(set.hasDistinctValues()).isTrue();
        assertThat(Int2IntMultimap.copyOf(set).hasDistinctValues()).isTrue();
        set.put(1, 2);
        assertThat(Int2IntMultimap.copyOf(set).hasDistinctValues()).isTrue();

        Obj2ObjMultimap<String, Integer> list = Obj2ObjMultimap.list();
        list.put("a", 1);
        assertThat(Obj2ObjMultimap.copyOf(list).hasDistinctValues()).isFalse();
        assertThat(Obj2ObjMultimap.copyOf(Obj2ObjMultimap.set()).hasDistinctValues()).isTrue();
        assertThat(Int2BooleanMultimap.of().hasDistinctValues()).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = { "Boolean", "Byte", "Char", "Short", "Int", "Long", "Float", "Double", "Obj" })
    void identityMapsAndTheirCopiesAreIdentityKeyed(String value) throws Exception {
        for (String factory : List.of("identity", "concurrentIdentity", "weakIdentity", "concurrentWeakIdentity")) {
            Object source = objectMap("map", value, "Map").getMethod(factory).invoke(null);
            for (Object map : withCopies(source, value)) {
                assertThat(map).as(factory).isInstanceOf(IdentityKeyed.class);
            }
        }
        Object source = objectMap("map", value, "Map").getMethod("create").invoke(null);
        for (Object map : withCopies(source, value)) {
            assertThat(map).isNotInstanceOfAny(IdentityKeyed.class, CustomKeyed.class);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = { "identity", "concurrentIdentity", "weakIdentity", "concurrentWeakIdentity" })
    void identitySetsAndTheirCopiesAreIdentityKeyed(String factory) throws Exception {
        ObjSet<?> source = (ObjSet<?>) ObjSet.class.getMethod(factory).invoke(null);
        ObjOrderedSet<?> ordered = ObjOrderedSet.copyOf(source);
        Stream.of(source, ObjSet.copyOf(source), ordered, ordered.reversed(), ObjCollection.copyOf(source))
                .forEach(set -> assertThat(set).isInstanceOf(IdentityKeyed.class));
        assertThat(ObjCollection.copyOf(ordered)).isSameAs(ordered);

        assertThat(Obj2ObjMap.copyOf(new IdentityHashMap<>())).isInstanceOf(IdentityKeyed.class);
        assertThat(ObjSet.copyOf(ObjSet.create())).isNotInstanceOf(IdentityKeyed.class);
    }

    @Test
    void collectionCopyOfAnIdentitySetComparesWithIdentity() {
        ObjSet<String> source = ObjSet.identity();
        String element = new String("a");
        source.add(element);

        ObjCollection<String> copy = ObjCollection.copyOf(source);
        source.clear();

        assertThat(copy.contains(element)).isTrue();
        assertThat(copy.contains(new String("a"))).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = { "Boolean", "Byte", "Char", "Short", "Int", "Long", "Float", "Double", "Obj" })
    void customMapsAndTheirCopiesExposeTheStrategy(String value) throws Exception {
        HashStrategy<Object> strategy = new HashStrategy<>() {

            @Override
            public int hashCode(Object key) {
                return 0;
            }

            @Override
            public boolean equals(Object a, Object b) {
                return a == b;
            }

        };
        Object source = objectMap("map", value, "Map").getMethod("custom", HashStrategy.class).invoke(null, strategy);
        for (Object map : withCopies(source, value)) {
            assertThat(map).isInstanceOfSatisfying(CustomKeyed.class,
                    custom -> assertThat(custom.strategy()).isSameAs(strategy));
        }
    }

}
