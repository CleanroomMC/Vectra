/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.map.ints.Int2ObjSortedMap;
import com.cleanroommc.vectra.api.table.objs.ObjInt2LongTable;
import com.cleanroommc.vectra.api.text.Prefix2ObjMap;
import com.cleanroommc.vectra.api.trait.ComparatorOrdered;
import com.cleanroommc.vectra.api.trait.Multimap;
import com.cleanroommc.vectra.api.trait.Sized;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.PriorityQueue;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class FactoriesTest {

    private static List<Class<?>> collectionInterfaces() throws IOException, URISyntaxException,
            ClassNotFoundException {
        Path root = Path.of(Class.forName("com.cleanroommc.vectra.api.set.ints.IntSet")
                        .getProtectionDomain()
                        .getCodeSource()
                        .getLocation()
                        .toURI());
        List<Class<?>> out = new ArrayList<>();
        try (Stream<Path> files = Files.walk(root.resolve("com/cleanroommc/vectra/api"))) {
            for (Path file : files.toList()) {
                String rel = root.relativize(file).toString();
                if (!rel.endsWith(".class")
                        || rel.contains("$")
                        || rel.contains("/function/")
                        || rel.contains("/trait/")) {
                    continue;
                }
                Class<?> type = Class.forName(rel.replace('/', '.').replace(".class", ""));
                if (type.isInterface()
                        && !type.isAnnotation()
                        && type != Vectra.class
                        && !type.getSimpleName().endsWith("Cursor")
                        && !type.getSimpleName().endsWith("Iterator")) {
                    out.add(type);
                }
            }
        }
        return out;
    }

    @Test
    void everyInterfaceDescribesItsTypeArguments() throws Exception {
        for (Class<?> type : collectionInterfaces()) {
            assertThat(Vectra.class).isAssignableFrom(type);
            assertThat(Sized.class).isAssignableFrom(type);
            VectraMetadata metadata = type.getDeclaredAnnotation(VectraMetadata.class);
            assertThat(metadata).as(type.getName()).isNotNull();
            assertThat(metadata.genericArity()).as(type.getName()).isEqualTo(type.getTypeParameters().length);
            assertThat(Multimap.class.isAssignableFrom(type))
                    .as(type.getName())
                    .isEqualTo(metadata.kind() == VectraKind.MULTIMAP);
            boolean sorted = List.of(NavigableSet.class, NavigableMap.class, PriorityQueue.class)
                    .contains(metadata.jdkEquivalent());
            assertThat(ComparatorOrdered.class.isAssignableFrom(type)).as(type.getName()).isEqualTo(sorted);
            long arguments = Stream.of(metadata.keyType(), metadata.columnType(), metadata.valueType())
                    .filter(slot -> slot == Object.class)
                    .count();
            assertThat(arguments).as(type.getName()).isEqualTo(metadata.genericArity());
        }
    }

    @Test
    void metadataDistinguishesFixedKeysAndPrimitiveSlots() {
        VectraMetadata map = Int2ObjSortedMap.class.getAnnotation(VectraMetadata.class);
        assertThat(map.kind()).isEqualTo(VectraKind.MAP);
        assertThat(map.jdkEquivalent()).isEqualTo(NavigableMap.class);
        assertThat(map.keyType()).isEqualTo(int.class);
        assertThat(map.columnType()).isEqualTo(void.class);
        assertThat(map.valueType()).isEqualTo(Object.class);

        VectraMetadata table = ObjInt2LongTable.class.getAnnotation(VectraMetadata.class);
        assertThat(table.kind()).isEqualTo(VectraKind.TABLE);
        assertThat(table.keyType()).isEqualTo(Object.class);
        assertThat(table.columnType()).isEqualTo(int.class);
        assertThat(table.valueType()).isEqualTo(long.class);

        VectraMetadata prefix = Prefix2ObjMap.class.getAnnotation(VectraMetadata.class);
        assertThat(prefix.keyType()).isEqualTo(String.class);
        assertThat(prefix.genericArity()).isOne();
    }

    @Test
    void everyInterfaceHasFactories() throws Exception {
        List<Class<?>> types = collectionInterfaces();
        assertThat(types).hasSizeGreaterThan(90);
        for (Class<?> type : types) {
            List<String> names = Stream.of(type.getDeclaredMethods())
                    .filter(m -> Modifier.isStatic(m.getModifiers()) && Modifier.isPublic(m.getModifiers()))
                    .map(Method::getName)
                    .toList();
            assertThat(names).as(type.getSimpleName()).contains("of", "copyOf", "builder");
            for (Method m : type.getDeclaredMethods()) {
                if (!Modifier.isStatic(m.getModifiers()) || m.getParameterCount() != 0) {
                    continue;
                }
                Object made = m.invoke(null);
                if (m.getName().equals("builder")) {
                    made = made.getClass().getMethod("build").invoke(made);
                }
                assertThat(made).as(type.getSimpleName() + "." + m.getName()).isInstanceOf(type);
            }
        }
    }

}
