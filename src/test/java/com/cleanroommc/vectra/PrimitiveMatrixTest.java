/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Runs every map, set, list and table of the byte, short, char, float, double and boolean families against a JDK
 * model, through the boxed views and through the primitive methods by reflection.
 */
class PrimitiveMatrixTest {

    private static final List<String> TYPES = List.of("Byte", "Short", "Char", "Int", "Long", "Float", "Double",
            "Boolean", "Obj");
    private static final Set<String> OLD = Set.of("Int", "Long", "Obj");
    private static final float[] FLOATS = {
            0.0F, -0.0F, Float.NaN, Float.intBitsToFloat(0x7FC00001), 1.5F, -1.5F, Float.POSITIVE_INFINITY,
            Float.NEGATIVE_INFINITY, Float.MIN_VALUE, -Float.MAX_VALUE
    };
    private static final double[] DOUBLES = {
            0.0, -0.0, Double.NaN, Double.longBitsToDouble(0x7FF8000000000001L), 1.5, -1.5, Double.POSITIVE_INFINITY,
            Double.NEGATIVE_INFINITY, Double.MIN_VALUE, -Double.MAX_VALUE
    };

    private static String pkg(String type) {
        return type.toLowerCase() + "s";
    }

    private static Class<?> primitive(String type) {
        return switch (type) {
            case "Byte" -> byte.class;
            case "Short" -> short.class;
            case "Char" -> char.class;
            case "Int" -> int.class;
            case "Long" -> long.class;
            case "Float" -> float.class;
            case "Double" -> double.class;
            case "Boolean" -> boolean.class;
            default -> Object.class;
        };
    }

    private static Object sample(String type, Random r) {
        int n = r.nextInt(-24, 24);
        return switch (type) {
            case "Byte" -> r.nextInt(16) == 0 ? Byte.MIN_VALUE : (byte) n;
            case "Short" -> r.nextInt(16) == 0 ? Short.MAX_VALUE : (short) n;
            case "Char" -> r.nextInt(16) == 0 ? Character.MAX_VALUE : (char) (n + 24);
            case "Int" -> n;
            case "Long" -> r.nextInt(16) == 0 ? Long.MIN_VALUE : (long) n;
            case "Float" -> r.nextBoolean() ? FLOATS[r.nextInt(FLOATS.length)] : (float) n;
            case "Double" -> r.nextBoolean() ? DOUBLES[r.nextInt(DOUBLES.length)] : (double) n;
            case "Boolean" -> r.nextBoolean();
            default -> "s" + n;
        };
    }

    private static Object plusOne(String type, Object old) {
        return switch (type) {
            case "Byte" -> (byte) ((Byte) old + 1);
            case "Short" -> (short) ((Short) old + 1);
            case "Char" -> (char) ((Character) old + 1);
            case "Int" -> (Integer) old + 1;
            case "Long" -> (Long) old + 1;
            case "Float" -> (Float) old + 1;
            case "Double" -> (Double) old + 1;
            default -> throw new IllegalArgumentException(type);
        };
    }

    private static Object zero(String type) {
        return switch (type) {
            case "Byte" -> (byte) 0;
            case "Short" -> (short) 0;
            case "Char" -> (char) 0;
            case "Int" -> 0;
            case "Long" -> 0L;
            case "Float" -> 0.0F;
            case "Double" -> 0.0;
            default -> throw new IllegalArgumentException(type);
        };
    }

    /**
     * Public static no-argument factories that make a fresh mutable instance. Identity and weak forms are left out,
     * since the JDK models compare with {@code equals} and hold keys strongly.
     */
    private static List<Method> factories(String name) {
        Class<?> type;
        try {
            type = Class.forName(name);
        } catch (ClassNotFoundException e) {
            return List.of();
        }
        return Stream.of(type.getDeclaredMethods())
                .filter(m -> Modifier.isStatic(m.getModifiers()) && Modifier.isPublic(m.getModifiers()))
                .filter(m -> m.getParameterCount() == 0 && !m.getName().equals("of") && !m.getName().equals("builder"))
                .filter(m -> !m.getName().contains("Identity")
                        && !m.getName().contains("identity")
                        && !m.getName().contains("weak")
                        && !m.getName().contains("Weak"))
                .sorted((a, b) -> a.getName().compareTo(b.getName()))
                .toList();
    }

    private static Object invoke(Object target, String name, List<Class<?>> types, Object... args) throws Exception {
        Method m = target.getClass().getMethod(name, types.toArray(Class<?>[]::new));
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    @SuppressWarnings("unchecked")
    private static <T> T view(Object target, String name) throws Exception {
        return (T) invoke(target, name, List.of());
    }

    private static void map(String k, String v, Method factory) throws Exception {
        Object map = factory.invoke(null);
        Map<Object, Object> boxed = view(map, "asMap");
        Map<Object, Object> model = switch (factory.getName()) {
            case "linked" -> new LinkedHashMap<>();
            case "tree" -> new TreeMap<>();
            default -> new HashMap<>();
        };
        List<Class<?>> key = List.of(primitive(k));
        Random r = new Random(k.hashCode() * 31L + v.hashCode());
        for (int i = 0; i < 3000; i++) {
            Object kk = sample(k, r);
            switch (r.nextInt(6)) {
                case 0, 1 -> {
                    Object vv = sample(v, r);
                    assertThat(boxed.put(kk, vv)).isEqualTo(model.put(kk, vv));
                }
                case 2 -> assertThat(boxed.remove(kk)).isEqualTo(model.remove(kk));
                case 3 -> {
                    assertThat(boxed.get(kk)).isEqualTo(model.get(kk));
                    assertThat(invoke(map, "containsKey", key, kk)).isEqualTo(model.containsKey(kk));
                }
                case 4 -> {
                    if (model.containsKey(kk)) {
                        assertThat(invoke(map, "get", key, kk)).isEqualTo(model.get(kk));
                    }
                }
                default -> {
                    if (!v.equals("Boolean") && !v.equals("Obj")) {
                        Object old = model.getOrDefault(kk, zero(v));
                        Object expected = plusOne(v, old);
                        Object one = plusOne(v, zero(v));
                        assertThat(invoke(map, "addAndGet", List.of(primitive(k), primitive(v)), kk,
                                one)).isEqualTo(expected);
                        model.put(kk, expected);
                    } else if (v.equals("Boolean")) {
                        boolean expected = !(Boolean) model.getOrDefault(kk, false);
                        assertThat(invoke(map, "flip", key, kk)).isEqualTo(expected);
                        model.put(kk, expected);
                    } else {
                        Object vv = sample(v, r);
                        assertThat(invoke(map, "put", List.of(primitive(k), primitive(v)), kk, vv)
                                        == null).isEqualTo(v.equals("Obj") && !model.containsKey(kk));
                        model.put(kk, vv);
                    }
                }
            }
            assertThat(invoke(map, "size", List.of())).isEqualTo(model.size());
        }
        assertThat(boxed).isEqualTo(model);
        assertThat(map.hashCode()).isEqualTo(model.hashCode());
        if (!(model instanceof HashMap<?, ?>) || model instanceof LinkedHashMap<?, ?>) {
            assertThat(new ArrayList<>(boxed.keySet())).containsExactlyElementsOf(model.keySet());
        }
        String copyOf = "com.cleanroommc.vectra.api.map." + pkg(k) + "." + k + "2" + v + "Map";
        Object copy = Class.forName(copyOf).getMethod("copyOf", Class.forName(copyOf)).invoke(null, map);
        assertThat(copy).isEqualTo(map);
        assertThat(copy.hashCode()).isEqualTo(map.hashCode());
    }

    private static void collection(String e, Object target, Collection<Object> boxed, Collection<Object> model)
            throws Exception {
        List<Class<?>> elem = List.of(primitive(e));
        Random r = new Random(e.hashCode());
        for (int i = 0; i < 3000; i++) {
            Object x = sample(e, r);
            switch (r.nextInt(4)) {
                case 0, 1 -> assertThat(boxed.add(x)).isEqualTo(model.add(x));
                case 2 -> assertThat(boxed.remove(x)).isEqualTo(model.remove(x));
                default -> assertThat(invoke(target, "contains", elem, x)).isEqualTo(model.contains(x));
            }
            assertThat(boxed).hasSameSizeAs(model);
        }
        assertThat(boxed).isEqualTo(model);
        assertThat(target.hashCode()).isEqualTo(model.hashCode());
        if (!(model instanceof HashSet<?>) || model instanceof LinkedHashSet<?>) {
            assertThat(new ArrayList<>(boxed)).containsExactlyElementsOf(model);
        }
    }

    private static void list(String e, Method factory) throws Exception {
        Object list = factory.invoke(null);
        List<Object> boxed = view(list, "asList");
        List<Object> model = new ArrayList<>();
        List<Class<?>> elem = List.of(primitive(e));
        Random r = new Random(e.hashCode() + 7L);
        for (int i = 0; i < 4000; i++) {
            Object x = sample(e, r);
            int n = model.size();
            switch (r.nextInt(7)) {
                case 0, 1 -> {
                    boxed.add(x);
                    model.add(x);
                }
                case 2 -> {
                    int at = r.nextInt(n + 1);
                    boxed.add(at, x);
                    model.add(at, x);
                }
                case 3 -> {
                    if (n > 0) {
                        int at = r.nextInt(n);
                        assertThat(boxed.remove(at)).isEqualTo(model.remove(at));
                    }
                }
                case 4 -> {
                    if (n > 0) {
                        int at = r.nextInt(n);
                        assertThat(boxed.set(at, x)).isEqualTo(model.set(at, x));
                    }
                }
                case 5 -> {
                    assertThat(invoke(list, "indexOf", elem, x)).isEqualTo(model.indexOf(x));
                    assertThat(invoke(list, "lastIndexOf", elem, x)).isEqualTo(model.lastIndexOf(x));
                }
                default -> {
                    if (n > 0) {
                        int at = r.nextInt(n);
                        assertThat(invoke(list, "get", List.of(int.class), at)).isEqualTo(model.get(at));
                        if (e.equals("Boolean")) {
                            boolean expected = !(Boolean) model.get(at);
                            assertThat(invoke(list, "flip", List.of(int.class), at)).isEqualTo(expected);
                            model.set(at, expected);
                        }
                    }
                }
            }
        }
        assertThat(boxed).isEqualTo(model);
        assertThat(list.hashCode()).isEqualTo(model.hashCode());
        Class<?> filter = Stream.of(list.getClass().getMethods())
                .filter(m -> m.getName().equals("removeIf") && m.getParameterCount() == 1)
                .findFirst()
                .orElseThrow()
                .getParameterTypes()[0];
        invoke(list, "removeIf", List.of(filter), predicate(filter));
        model.removeIf(x -> x.hashCode() % 3 == 0);
        assertThat(boxed).isEqualTo(model);
    }

    /**
     * A primitive predicate that removes the elements whose boxed hash code is a multiple of 3.
     */
    private static Object predicate(Class<?> type) {
        return java.lang.reflect.Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] { type }, (proxy, method,
                        args) -> switch (method.getName()) {
                    case "test" -> args[0].hashCode() % 3 == 0;
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    default -> method.invoke(proxy, args);
                });
    }

    private static void table(String row, String column, String v, Method factory) throws Exception {
        Object table = factory.invoke(null);
        Map<List<Object>, Object> model = new HashMap<>();
        List<Class<?>> cell = List.of(primitive(row), primitive(column));
        List<Class<?>> put = List.of(primitive(row), primitive(column), primitive(v));
        Random r = new Random(Objects.hash(row, column, v));
        for (int i = 0; i < 400; i++) {
            Object rk = sample(row, r);
            Object ck = sample(column, r);
            List<Object> at = List.of(rk, ck);
            switch (r.nextInt(4)) {
                case 0, 1 -> {
                    Object vv = sample(v, r);
                    invoke(table, "put", put, rk, ck, vv);
                    model.put(at, vv);
                }
                case 2 -> {
                    if (model.containsKey(at)) {
                        assertThat(invoke(table, "remove", cell, rk, ck)).isEqualTo(model.remove(at));
                    } else {
                        invoke(table, "remove", cell, rk, ck);
                    }
                }
                default -> {
                    assertThat(invoke(table, "contains", cell, rk, ck)).isEqualTo(model.containsKey(at));
                    if (model.containsKey(at)) {
                        assertThat(invoke(table, "get", cell, rk, ck)).isEqualTo(model.get(at));
                    }
                }
            }
            assertThat(invoke(table, "size", List.of())).isEqualTo(model.size());
        }
    }

    @TestFactory
    Stream<DynamicTest> maps() {
        List<DynamicTest> out = new ArrayList<>();
        for (String k : TYPES) {
            for (String v : TYPES) {
                if (OLD.contains(k) && OLD.contains(v)) {
                    continue;
                }
                String iface = "com.cleanroommc.vectra.api.map." + pkg(k) + "." + k + "2" + v + "Map";
                for (Method factory : factories(iface)) {
                    out.add(DynamicTest.dynamicTest(k + "2" + v + "Map." + factory.getName(), () -> map(k, v,
                                    factory)));
                }
            }
        }
        assertThat(out).hasSizeGreaterThanOrEqualTo(252);
        return out.stream();
    }

    @TestFactory
    Stream<DynamicTest> sets() {
        List<DynamicTest> out = new ArrayList<>();
        for (String e : TYPES) {
            if (OLD.contains(e)) {
                continue;
            }
            for (Method factory : factories("com.cleanroommc.vectra.api.set." + pkg(e) + "." + e + "Set")) {
                out.add(DynamicTest.dynamicTest(e + "Set." + factory.getName(), () -> {
                    Object set = factory.invoke(null);
                    Set<Object> boxed = view(set, "asSet");
                    Set<Object> model = switch (factory.getName()) {
                        case "linked" -> new LinkedHashSet<>();
                        case "tree" -> new TreeSet<>();
                        default -> new HashSet<>();
                    };
                    collection(e, set, boxed, model);
                }));
            }
        }
        assertThat(out).hasSizeGreaterThanOrEqualTo(20);
        return out.stream();
    }

    @TestFactory
    Stream<DynamicTest> lists() {
        List<DynamicTest> out = new ArrayList<>();
        for (String e : TYPES) {
            if (OLD.contains(e)) {
                continue;
            }
            for (Method factory : factories("com.cleanroommc.vectra.api.list." + pkg(e) + "." + e + "List")) {
                out.add(DynamicTest.dynamicTest(e + "List." + factory.getName(), () -> list(e, factory)));
            }
        }
        assertThat(out).hasSizeGreaterThanOrEqualTo(6);
        return out.stream();
    }

    @TestFactory
    Stream<DynamicTest> tables() {
        List<DynamicTest> out = new ArrayList<>();
        for (String row : TYPES) {
            for (String column : TYPES) {
                for (String v : TYPES) {
                    if (OLD.contains(row) && OLD.contains(column) && OLD.contains(v)) {
                        continue;
                    }
                    String iface = "com.cleanroommc.vectra.api.table." + pkg(row) + "." + row + column + "2" + v
                            + "Table";
                    for (Method factory : factories(iface)) {
                        out.add(DynamicTest.dynamicTest(row + column + "2" + v + "Table." + factory.getName(),
                                () -> table(row, column, v, factory)));
                    }
                }
            }
        }
        assertThat(out).hasSizeGreaterThanOrEqualTo(555);
        return out.stream();
    }

}
