/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import com.cleanroommc.vectra.api.Vectra;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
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
