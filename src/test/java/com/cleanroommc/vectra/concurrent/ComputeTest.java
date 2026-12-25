/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent;

import com.cleanroommc.vectra.concurrent.ints.ConcurrentInt2IntHashMap;

import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static com.cleanroommc.vectra.Threads.THREADS;
import static com.cleanroommc.vectra.Threads.concurrently;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Runs the compute methods of every concurrent map and table. A mapping function runs once per call, and other writes
 * to its key wait for it.
 */
@Timeout(value = 30, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class ComputeTest {

    private static final int KEY = 7;
    private static final int ROUNDS = 200;

    static List<Class<?>> maps() throws IOException, URISyntaxException {
        Path root = Path.of(ConcurrentInt2IntHashMap.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        try (var files = Files.walk(root.resolve("com/cleanroommc/vectra/concurrent"))) {
            List<Class<?>> maps = new ArrayList<>();
            for (Path file : (Iterable<Path>) files.sorted()::iterator) {
                String name = root.relativize(file).toString();
                if (name.endsWith(".class") && !name.contains("$")) {
                    Class<?> type = load(name.substring(0, name.length() - 6).replace('/', '.'));
                    if (Modifier.isPublic(type.getModifiers()) && find(type, "computeIfAbsent") != null) {
                        maps.add(type);
                    }
                }
            }
            assertThat(maps).hasSizeGreaterThan(100);
            return maps;
        }
    }

    /** Each map with each method that remaps a present value. */
    static Stream<Arguments> remappings() throws IOException, URISyntaxException {
        return maps()
                .stream()
                .flatMap(type -> Stream.of("computeIfPresent", "compute", "merge", "updateAndGet", "getAndUpdate")
                        .filter(name -> find(type, name) != null)
                        .map(name -> Arguments.of(type, name)));
    }

    private static Class<?> load(String name) {
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException e) {
            throw new AssertionError(e);
        }
    }

    private static Method find(Class<?> type, String name) {
        return Arrays.stream(type.getMethods())
                .filter(m -> m.getName().equals(name) && !m.isBridge())
                .findFirst()
                .orElse(null);
    }

    private static Object create(Class<?> type) {
        try {
            return type.getConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    private static int keyCount(Class<?> type) {
        return find(type, "computeIfAbsent").getParameterCount() - 1;
    }

    private static int keys(Method method, int max) {
        return method.getParameterTypes()[0] == byte.class ? Math.min(max, 256) : max;
    }

    /** Keys, then the value of a merge, then the function. */
    private static Object[] args(Method method, int key, Object function) {
        Class<?>[] types = method.getParameterTypes();
        boolean merge = method.getName().equals("merge");
        int keys = types.length - (merge ? 2 : 1);
        Object[] args = new Object[types.length];
        for (int i = 0; i < keys; i++) {
            args[i] = types[i].isPrimitive() ? number(types[i], key) : ("key" + key).intern();
        }
        if (merge) {
            args[keys] = number(types[keys].isPrimitive() ? types[keys] : int.class, 100);
        }
        args[types.length - 1] = function;
        return args;
    }

    private static Object number(Class<?> type, int n) {
        Function<Integer, Object> to = type == byte.class
                ? i -> (byte) (int) i
                : type == short.class
                        ? i -> (short) (int) i
                        : type == char.class
                                ? i -> (char) (int) i
                                : type == long.class
                                        ? i -> (long) i
                                        : type == float.class
                                                ? i -> (float) i
                                                : type == double.class
                                                        ? i -> (double) i
                                                        : type == boolean.class ? i -> i % 2 != 0 : i -> i;
        return to.apply(n);
    }

    private static Class<?> valueType(Class<?> type) {
        Class<?> value = find(type, "put").getParameterTypes()[keyCount(type)];
        return value.isPrimitive() ? value : int.class;
    }

    /** The {@code n}th value of the map's value type. Object values are integers. */
    private static Object value(Class<?> type, int n) {
        return number(valueType(type), n);
    }

    private static Object absent(Class<?> type) {
        Class<?> value = find(type, "put").getParameterTypes()[keyCount(type)];
        return value.isPrimitive() ? number(value, 0) : null;
    }

    private static Object current(String name, Object[] in) {
        return name.equals("merge") ? in[0] : in[in.length - 1];
    }

    private static Object increment(Class<?> type, Object current) {
        return switch (current) {
            case Boolean b -> !b;
            case Character c -> value(type, c + 1);
            default -> value(type, ((Number) current).intValue() + 1);
        };
    }

    private static Object function(Method method, Function<Object[], Object> body) {
        Class<?> type = method.getParameterTypes()[method.getParameterCount() - 1];
        Method single = Arrays.stream(type.getMethods())
                .filter(m -> Modifier.isAbstract(m.getModifiers()))
                .findFirst()
                .orElseThrow();
        return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] { type }, (_, invoked, in) -> {
            if (!invoked.equals(single)) {
                throw new AssertionError(invoked);
            }
            return body.apply(in);
        });
    }

    private static Object get(Class<?> type, Object map, Object[] args) {
        return call(find(type, "get"), map, Arrays.copyOf(args, keyCount(type)));
    }

    private static void put(Class<?> type, Object map, Object[] args, Object value) {
        Object[] put = Arrays.copyOf(args, keyCount(type) + 1);
        put[put.length - 1] = value;
        call(find(type, "put"), map, put);
    }

    private static void remove(Class<?> type, Object map, Object[] args) {
        Method remove = Arrays.stream(type.getMethods())
                .filter(m -> m.getName().equals("remove") && !m.isBridge() && m.getParameterCount() == keyCount(type))
                .findFirst()
                .orElseThrow();
        call(remove, map, Arrays.copyOf(args, keyCount(type)));
    }

    private static Object call(Method method, Object map, Object[] args) {
        try {
            return method.invoke(map, args);
        } catch (InvocationTargetException e) {
            // Errors are rethrown unwrapped so a runaway recursion does not build a cause chain Gradle cannot report
            if (e.getCause() instanceof RuntimeException cause) {
                throw cause;
            }
            if (e.getCause() instanceof Error cause) {
                throw cause;
            }
            throw new AssertionError(e.getCause());
        } catch (IllegalAccessException e) {
            throw new AssertionError(e);
        }
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            throw new AssertionError(e);
        }
    }

    private static void pause() {
        try {
            Thread.sleep(5);
        } catch (InterruptedException e) {
            throw new AssertionError(e);
        }
    }

    @ParameterizedTest
    @MethodSource("maps")
    void computesAbsentKeyOnce(Class<?> type) throws Exception {
        Method method = find(type, "computeIfAbsent");
        for (int round = 0; round < 3; round++) {
            Object map = create(type);
            AtomicInteger calls = new AtomicInteger();
            Object mapping = function(method, _ -> {
                calls.incrementAndGet();
                pause();
                return value(type, 1);
            });
            concurrently(_ -> assertThat(call(method, map, args(method, KEY, mapping))).isEqualTo(value(type, 1)));
            assertThat(calls).hasValue(1);
        }
    }

    @ParameterizedTest
    @MethodSource("maps")
    void computesOncePerKeyWhileResizing(Class<?> type) throws Exception {
        Method method = find(type, "computeIfAbsent");
        Object map = create(type);
        AtomicInteger calls = new AtomicInteger();
        Object mapping = function(method, _ -> {
            calls.incrementAndGet();
            return value(type, 1);
        });
        int keys = keys(method, 5_000);
        // Object keys are held here so weak maps keep them
        List<Object[]> args = IntStream.range(0, keys).mapToObj(k -> args(method, k, mapping)).toList();
        concurrently(_ -> args.forEach(a -> call(method, map, a)));
        assertThat(calls).hasValue(keys);
        for (Object[] a : args) {
            assertThat(get(type, map, a)).isEqualTo(value(type, 1));
        }
    }

    @ParameterizedTest
    @MethodSource("remappings")
    void remapsOncePerCall(Class<?> type, String name) throws Exception {
        Method method = find(type, name);
        Object map = create(type);
        AtomicInteger calls = new AtomicInteger();
        Object remapping = function(method, in -> {
            calls.incrementAndGet();
            return increment(type, current(name, in));
        });
        Object[] args = args(method, KEY, remapping);
        put(type, map, args, value(type, 1));
        concurrently(_ -> {
            for (int i = 0; i < ROUNDS; i++) {
                call(method, map, args);
            }
        });
        assertThat(calls).hasValue(THREADS * ROUNDS);
        assertThat(get(type, map, args)).isEqualTo(value(type, 1 + THREADS * ROUNDS));
    }

    @ParameterizedTest
    @MethodSource("maps")
    void makesWritesWaitForAbsentKey(Class<?> type) throws Exception {
        writesWait(type, find(type, "computeIfAbsent"), "computeIfAbsent", false);
    }

    @ParameterizedTest
    @MethodSource("remappings")
    void makesWritesWaitForPresentKey(Class<?> type, String name) throws Exception {
        writesWait(type, find(type, name), name, true);
    }

    @ParameterizedTest
    @MethodSource("maps")
    void resizesWhileComputing(Class<?> type) throws Exception {
        for (String name : new String[] { "computeIfAbsent", "computeIfPresent" }) {
            Method method = find(type, name);
            if (method == null) {
                continue;
            }
            Object map = create(type);
            var held = new Held(type, method);
            Object[] args = args(method, KEY, held.function);
            boolean present = !name.equals("computeIfAbsent");
            if (present) {
                put(type, map, args, value(type, 1));
            }
            Thread computing = held.start(map, args);
            int keys = keys(method, 3_000);
            List<Object[]> others = IntStream.range(0, keys)
                    .filter(k -> k != KEY)
                    .mapToObj(k -> args(method, k, null))
                    .toList();
            others.forEach(a -> put(type, map, a, value(type, 3)));
            assertThat(get(type, map, args)).isEqualTo(present ? value(type, 1) : absent(type));
            held.finish(computing);
            assertThat(get(type, map, args)).isEqualTo(value(type, 2));
            for (Object[] a : others) {
                assertThat(get(type, map, a)).isEqualTo(value(type, 3));
            }
        }
    }

    @ParameterizedTest
    @MethodSource("maps")
    void releasesKeyWhenMappingThrows(Class<?> type) throws Exception {
        for (String name : new String[] {
                "computeIfAbsent", "computeIfPresent", "compute", "merge", "updateAndGet", "getAndUpdate"
        }) {
            Method method = find(type, name);
            if (method == null) {
                continue;
            }
            Object map = create(type);
            Object failing = function(method, _ -> {
                throw new UnsupportedOperationException();
            });
            Object[] args = args(method, KEY, failing);
            boolean present = !name.equals("computeIfAbsent");
            if (present) {
                put(type, map, args, value(type, 1));
            }
            assertThatThrownBy(() -> call(method, map, args)).isInstanceOf(UnsupportedOperationException.class);
            assertThat(get(type, map, args)).isEqualTo(present ? value(type, 1) : absent(type));
            put(type, map, args, value(type, 3));
            assertThat(get(type, map, args)).isEqualTo(value(type, 3));
        }
    }

    @ParameterizedTest
    @MethodSource("maps")
    void rejectsRecursionOnSameKey(Class<?> type) throws Exception {
        for (String name : new String[] { "computeIfAbsent", "computeIfPresent" }) {
            Method method = find(type, name);
            if (method == null) {
                continue;
            }
            Object map = create(type);
            Object[] args = args(method, KEY, null);
            // Once only, so a map that lets the write through fails instead of recursing forever
            var written = new AtomicBoolean();
            args[args.length - 1] = function(method, _ -> {
                if (written.compareAndSet(false, true)) {
                    put(type, map, args, value(type, 3));
                }
                return value(type, 2);
            });
            if (name.equals("computeIfPresent")) {
                put(type, map, args, value(type, 1));
            }
            assertThatThrownBy(() -> call(method, map, args))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Recursive update");
            put(type, map, args, value(type, 3));
            assertThat(get(type, map, args)).isEqualTo(value(type, 3));
        }
    }

    // A resize moves the hold, so the holder has to stay with it
    @ParameterizedTest
    @MethodSource("maps")
    void rejectsRecursionAfterResize(Class<?> type) throws Exception {
        for (String name : new String[] { "computeIfAbsent", "computeIfPresent" }) {
            Method method = find(type, name);
            if (method == null) {
                continue;
            }
            Object map = create(type);
            Object[] args = args(method, KEY, null);
            List<Object[]> others = IntStream.range(0, keys(method, 3_000))
                    .filter(k -> k != KEY)
                    .mapToObj(k -> args(method, k, null))
                    .toList();
            var written = new AtomicBoolean();
            args[args.length - 1] = function(method, _ -> {
                if (written.compareAndSet(false, true)) {
                    others.forEach(a -> put(type, map, a, value(type, 3)));
                    put(type, map, args, value(type, 3));
                }
                return value(type, 2);
            });
            if (name.equals("computeIfPresent")) {
                put(type, map, args, value(type, 1));
            }
            assertThatThrownBy(() -> call(method, map, args))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Recursive update");
        }
    }

    @ParameterizedTest
    @MethodSource("maps")
    void allowsRecursionAcrossKeys(Class<?> type) {
        Method method = find(type, "computeIfAbsent");
        Object map = create(type);
        int depth = keys(method, 100);
        List<Object[]> args = IntStream.range(0, depth).mapToObj(k -> args(method, k, null)).toList();
        for (int k = 0; k < depth; k++) {
            int next = k + 1;
            args.get(k)[args.get(k).length - 1] = function(method, _ -> {
                if (next < depth) {
                    call(method, map, args.get(next));
                }
                return value(type, 1);
            });
        }
        call(method, map, args.getFirst());
        for (Object[] a : args) {
            assertThat(get(type, map, a)).isEqualTo(value(type, 1));
        }
    }

    private void writesWait(Class<?> type, Method method, String name, boolean present) throws Exception {
        for (boolean removes : new boolean[] { false, true }) {
            Object map = create(type);
            var held = new Held(type, method);
            Object[] args = args(method, KEY, held.function);
            if (present) {
                put(type, map, args, value(type, 1));
            }
            Thread computing = held.start(map, args);
            var writer = new Thread(() -> {
                if (removes) {
                    remove(type, map, args);
                } else {
                    put(type, map, args, value(type, 3));
                }
            });
            writer.start();
            writer.join(20);
            assertThat(writer.isAlive()).isTrue();
            assertThat(get(type, map, args)).isEqualTo(present ? value(type, 1) : absent(type));
            held.finish(computing);
            writer.join();
            assertThat(get(type, map, args)).isEqualTo(removes ? absent(type) : value(type, 3));
        }
    }

    /**
     * A mapping function that stops until {@link #finish}, then returns the value of 2.
     */
    private static final class Held {

        final Object function;
        private final Method method;
        private final CountDownLatch entered = new CountDownLatch(1);
        private final CountDownLatch leave = new CountDownLatch(1);
        private final AtomicReference<Throwable> failure = new AtomicReference<>();

        Held(Class<?> type, Method method) {
            this.method = method;
            function = function(method, _ -> {
                entered.countDown();
                await(leave);
                return value(type, 2);
            });
        }

        Thread start(Object map, Object[] args) {
            var thread = new Thread(() -> call(method, map, args));
            thread.setUncaughtExceptionHandler((_, e) -> failure.set(e));
            thread.start();
            await(entered);
            return thread;
        }

        void finish(Thread thread) throws InterruptedException {
            leave.countDown();
            thread.join();
            assertThat(failure.get()).isNull();
        }

    }

}
