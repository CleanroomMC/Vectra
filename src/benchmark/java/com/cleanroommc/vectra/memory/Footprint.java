/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.memory;

import com.cleanroommc.vectra.concurrent.ints.ConcurrentInt2IntHashMap;
import com.cleanroommc.vectra.concurrent.longs.ConcurrentLong2IntHashMap;
import com.cleanroommc.vectra.concurrent.longs.ConcurrentLong2LongHashMap;
import com.cleanroommc.vectra.concurrent.longs.ConcurrentLong2ObjHashMap;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentObj2IntHashMap;
import com.cleanroommc.vectra.list.ints.IntArrayList;
import com.cleanroommc.vectra.map.ints.Int2IntHashMap;
import com.cleanroommc.vectra.map.longs.Long2IntHashMap;
import com.cleanroommc.vectra.map.longs.Long2LongHashMap;
import com.cleanroommc.vectra.map.longs.Long2ObjHashMap;
import com.cleanroommc.vectra.map.objs.Obj2IntHashMap;
import com.cleanroommc.vectra.set.ints.IntHashSet;
import com.cleanroommc.vectra.set.longs.LongHashSet;

import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Measures heap use and prints CSV. Run it with {@code -XX:+UseSerialGC}, whose full collections leave only live
 * objects.
 *
 * <ul>
 * <li>{@code retained} prints bytes per entry, averaged over eight sizes that spread across one doubling. A single size
 * would favour whichever table happens to be full there.
 * <li>{@code peak} prints the smallest {@code -Xmx} in MiB that fills a map with a million entries, above what the same
 * JVM needs for the keys alone. That covers the old and the new table during a resize.
 * </ul>
 */
public final class Footprint {

    private static final int PEAK_SIZE = 1_000_000;
    private static final Object VALUE = new Object();
    private static final String[] TYPES = {
            "Int2Int", "Int2Long", "Int2Obj", "Long2Int", "Long2Long", "Long2Obj", "Obj2Int", "Obj2Long", "Obj2Obj",
            "Ref2Int", "Ref2Long", "Ref2Obj", "IntSet", "LongSet", "ObjSet", "RefSet", "IntList", "LongList", "ObjList",
            "ConcurrentInt2Int", "ConcurrentInt2Long", "ConcurrentInt2Obj", "ConcurrentLong2Int", "ConcurrentLong2Long",
            "ConcurrentLong2Obj", "ConcurrentObj2Int", "ConcurrentObj2Long", "ConcurrentObj2Obj", "ConcurrentRef2Int",
            "ConcurrentRef2Long", "ConcurrentRef2Obj", "ConcurrentIntSet", "ConcurrentLongSet", "ConcurrentObjSet",
            "ConcurrentRefSet"
    };

    private static Object[] held;
    private static String[] names;

    private Footprint() { }

    public static void main(String[] args) throws Exception {
        switch (args[0]) {
            case "retained" -> retained();
            case "peak" -> peak();
            case "fill" -> {
                names = names(args[1], PEAK_SIZE);
                held = new Object[] { args[2].equals("none") ? null : fill(args[1], args[2], PEAK_SIZE) };
            }
            default -> throw new IllegalArgumentException(args[0]);
        }
    }

    private static void retained() {
        System.out.println("type,impl,size,bytes");
        for (int base : new int[] { 64, 1024, 65536 }) {
            for (String type : TYPES) {
                names = names(type, base * 2);
                for (String impl : impls(type)) {
                    double sum = 0;
                    for (int step = 0; step < 8; step++) {
                        int size = (int) (base * Math.pow(2, (step + 0.5) / 8));
                        sum += perEntry(type, impl, size);
                    }
                    System.out.printf("%s,%s,%d,%.2f%n", type, impl, base, sum / 8);
                }
            }
        }
    }

    private static double perEntry(String type, String impl, int size) {
        int copies = Math.max(1, (1 << 19) / size);
        held = new Object[copies];

        // The first map pays for class loading and lazily made JDK state
        fill(type, impl, size);
        long before = used();
        for (int i = 0; i < copies; i++) {
            held[i] = fill(type, impl, size);
        }
        long after = used();
        held = null;
        return (double) (after - before) / copies / size;
    }

    private static long used() {
        // Serial leaves some dead objects in place, except on every fourth full collection
        for (int i = 0; i < 4; i++) {
            System.gc();
        }
        return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();
    }

    private static void peak() throws IOException, InterruptedException {
        System.out.println("type,impl,mib");
        for (String type : new String[] {
                "Long2Int", "Long2Obj", "Obj2Int", "ConcurrentLong2Int", "ConcurrentObj2Int"
        }) {
            int base = smallestHeap(type, "none");
            for (String impl : impls(type)) {
                System.out.printf("%s,%s,%d%n", type, impl, smallestHeap(type, impl) - base);
            }
        }
    }

    private static int smallestHeap(String type, String impl) throws IOException, InterruptedException {
        int low = 2;
        int high = 512;
        while (low < high) {
            int mid = (low + high) >>> 1;
            Process process = new ProcessBuilder(ProcessHandle.current().info().command().orElseThrow(),
                    "-Xmx" + mid + "m", "-Xmn1m", "-XX:+UseSerialGC", "-cp", System.getProperty("java.class.path"),
                    Footprint.class.getName(), "fill", type, impl)
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .start();
            if (process.waitFor() == 0) {
                high = mid;
            } else {
                low = mid + 1;
            }
        }
        return low;
    }

    private static String[] impls(String type) {
        return type.startsWith("Concurrent")
                ? new String[] { "vectra", "jdk" }
                : new String[] { "vectra", "fastutil", "jdk" };
    }

    // String keys exist before the measurement, so only the map counts
    private static String[] names(String type, int count) {
        if (!type.contains("Obj") && !type.contains("Ref")) {
            return null;
        }
        String[] names = new String[count];
        for (int i = 0; i < count; i++) {
            names[i] = "minecraft:block_" + i;
            names[i].hashCode();
        }
        return names;
    }

    /**
     * Returns the {@code i}th of a sequence of distinct scattered keys.
     */
    private static long key(int i) {
        return (i + 1) * 0x9E3779B97F4A7C15L;
    }

    private static int intKey(int i) {
        return (i + 1) * 0x9E3779B9;
    }

    private static int value(int i) {
        return i + 1000;
    }

    private static Object fill(String type, String impl, int n) {
        switch (type + "/" + impl) {
            case "Int2Int/vectra" -> {
                var m = new Int2IntHashMap();
                for (int i = 0; i < n; i++) {
                    m.put(intKey(i), value(i));
                }
                return m;
            }
            case "Int2Int/fastutil" -> {
                var m = new Int2IntOpenHashMap();
                for (int i = 0; i < n; i++) {
                    m.put(intKey(i), value(i));
                }
                return m;
            }
            case "Long2Int/vectra" -> {
                var m = new Long2IntHashMap();
                for (int i = 0; i < n; i++) {
                    m.put(key(i), value(i));
                }
                return m;
            }
            case "Long2Int/fastutil" -> {
                var m = new Long2IntOpenHashMap();
                for (int i = 0; i < n; i++) {
                    m.put(key(i), value(i));
                }
                return m;
            }
            case "Long2Long/vectra" -> {
                var m = new Long2LongHashMap();
                for (int i = 0; i < n; i++) {
                    m.put(key(i), value(i));
                }
                return m;
            }
            case "Long2Long/fastutil" -> {
                var m = new Long2LongOpenHashMap();
                for (int i = 0; i < n; i++) {
                    m.put(key(i), value(i));
                }
                return m;
            }
            case "Long2Obj/vectra" -> {
                var m = new Long2ObjHashMap<Object>();
                for (int i = 0; i < n; i++) {
                    m.put(key(i), VALUE);
                }
                return m;
            }
            case "Long2Obj/fastutil" -> {
                var m = new Long2ObjectOpenHashMap<Object>();
                for (int i = 0; i < n; i++) {
                    m.put(key(i), VALUE);
                }
                return m;
            }
            case "Obj2Int/vectra" -> {
                var m = new Obj2IntHashMap<String>();
                for (int i = 0; i < n; i++) {
                    m.put(names[i], value(i));
                }
                return m;
            }
            case "Obj2Int/fastutil" -> {
                var m = new Object2IntOpenHashMap<String>();
                for (int i = 0; i < n; i++) {
                    m.put(names[i], value(i));
                }
                return m;
            }
            case "IntSet/vectra" -> {
                var s = new IntHashSet();
                for (int i = 0; i < n; i++) {
                    s.add(intKey(i));
                }
                return s;
            }
            case "IntSet/fastutil" -> {
                var s = new IntOpenHashSet();
                for (int i = 0; i < n; i++) {
                    s.add(intKey(i));
                }
                return s;
            }
            case "IntSet/jdk" -> {
                var s = new HashSet<Integer>();
                for (int i = 0; i < n; i++) {
                    s.add(intKey(i));
                }
                return s;
            }
            case "LongSet/vectra" -> {
                var s = new LongHashSet();
                for (int i = 0; i < n; i++) {
                    s.add(key(i));
                }
                return s;
            }
            case "LongSet/fastutil" -> {
                var s = new LongOpenHashSet();
                for (int i = 0; i < n; i++) {
                    s.add(key(i));
                }
                return s;
            }
            case "LongSet/jdk" -> {
                var s = new HashSet<Long>();
                for (int i = 0; i < n; i++) {
                    s.add(key(i));
                }
                return s;
            }
            case "IntList/vectra" -> {
                var l = new IntArrayList();
                for (int i = 0; i < n; i++) {
                    l.add(value(i));
                }
                return l;
            }
            case "IntList/fastutil" -> {
                var l = new it.unimi.dsi.fastutil.ints.IntArrayList();
                for (int i = 0; i < n; i++) {
                    l.add(value(i));
                }
                return l;
            }
            case "IntList/jdk" -> {
                var l = new ArrayList<Integer>();
                for (int i = 0; i < n; i++) {
                    l.add(value(i));
                }
                return l;
            }
            case "ConcurrentInt2Int/vectra" -> {
                var m = new ConcurrentInt2IntHashMap();
                for (int i = 0; i < n; i++) {
                    m.put(intKey(i), value(i));
                }
                return m;
            }
            case "ConcurrentLong2Int/vectra" -> {
                var m = new ConcurrentLong2IntHashMap();
                for (int i = 0; i < n; i++) {
                    m.put(key(i), value(i));
                }
                return m;
            }
            case "ConcurrentLong2Long/vectra" -> {
                var m = new ConcurrentLong2LongHashMap();
                for (int i = 0; i < n; i++) {
                    m.put(key(i), value(i));
                }
                return m;
            }
            case "ConcurrentLong2Obj/vectra" -> {
                var m = new ConcurrentLong2ObjHashMap<Object>();
                for (int i = 0; i < n; i++) {
                    m.put(key(i), VALUE);
                }
                return m;
            }
            case "ConcurrentObj2Int/vectra" -> {
                var m = new ConcurrentObj2IntHashMap<String>();
                for (int i = 0; i < n; i++) {
                    m.put(names[i], value(i));
                }
                return m;
            }
            default -> {
                return impl.equals("jdk") ? fillJdk(type, n) : fillByName(type, impl, n);
            }
        }
    }

    /**
     * Fills the Vectra or fastutil type named by {@code type}, calling {@code put} or {@code add} reflectively. The
     * boxes this makes are garbage by the time {@link #used} runs.
     */
    private static Object fillByName(String type, String impl, int n) {
        boolean concurrent = type.startsWith("Concurrent");
        String base = concurrent ? type.substring("Concurrent".length()) : type;
        String key = base.startsWith("Int")
                ? "Int"
                : base.startsWith("Long") ? "Long" : base.startsWith("Obj") ? "Obj" : "Ref";
        String rest = base.substring(key.length());
        String pkg = key.toLowerCase() + "s";
        String shape = switch (rest) {
            case "Set" -> "HashSet";
            case "List" -> "ArrayList";
            default -> rest + "HashMap";
        };
        String name;
        if (impl.equals("vectra")) {
            String family = concurrent
                    ? "concurrent"
                    : rest.equals("Set") ? "set" : rest.equals("List") ? "list" : "map";
            name = "com.cleanroommc.vectra." + family + "." + pkg + "." + (concurrent ? "Concurrent" : "") + key
                    + shape;
        } else {
            boolean objects = key.equals("Obj") || key.equals("Ref");
            String prefix = key.equals("Obj") ? "Object" : key.equals("Ref") ? "Reference" : key;
            name = "it.unimi.dsi.fastutil." + (objects ? "objects" : pkg) + "." + prefix
                    + switch (rest) {
                        case "Set" -> "OpenHashSet";
                        case "List" -> "ArrayList";
                        default -> rest.replace("2Obj", "2Object") + "OpenHashMap";
                    };
        }
        try {
            Object c = Class.forName(name).getConstructor().newInstance();
            for (var m : c.getClass().getMethods()) {
                boolean single = rest.equals("Set") || rest.equals("List");
                if (!m.getName().equals(single ? "add" : "put")
                        || m.getParameterCount() != (single ? 1 : 2)
                        || m.getParameterTypes()[0] != keyClass(key)
                        || !single && m.getParameterTypes()[1] != keyClass(rest.substring(1))) {
                    continue;
                }
                for (int i = 0; i < n; i++) {
                    Object k = key.equals("Int") ? (Object) intKey(i) : key.equals("Long") ? (Object) key(i) : names[i];
                    if (single) {
                        m.invoke(c, k);
                    } else {
                        Object v = rest.equals("2Int")
                                ? (Object) value(i)
                                : rest.equals("2Long") ? (Object) (long) value(i) : VALUE;
                        m.invoke(c, k, v);
                    }
                }
                return c;
            }
            throw new IllegalStateException("No put or add on " + name);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(name, e);
        }
    }

    private static Class<?> keyClass(String kind) {
        return switch (kind) {
            case "Int" -> int.class;
            case "Long" -> long.class;
            default -> Object.class;
        };
    }

    private static Object fillJdk(String type, int n) {
        boolean concurrent = type.startsWith("Concurrent");
        boolean identity = type.contains("Ref");
        if (type.endsWith("Set") || type.endsWith("List")) {
            Collection<Object> c = type.endsWith("List")
                    ? new ArrayList<>()
                    : concurrent
                            ? ConcurrentHashMap.newKeySet()
                            : identity ? Collections.newSetFromMap(new IdentityHashMap<>()) : new HashSet<>();
            for (int i = 0; i < n; i++) {
                c.add(type.contains("Int") ? (Object) intKey(i) : type.contains("Long") ? (Object) key(i) : names[i]);
            }
            return c;
        }
        Map<Object, Object> m = concurrent
                ? new ConcurrentHashMap<>()
                : identity ? new IdentityHashMap<>() : new HashMap<>();
        for (int i = 0; i < n; i++) {
            Object key = type.contains("Int2")
                    ? (Object) intKey(i)
                    : type.contains("Long2") ? (Object) key(i) : names[i];
            Object value = type.endsWith("2Int")
                    ? (Object) value(i)
                    : type.endsWith("2Long") ? (Object) (long) value(i) : VALUE;
            m.put(key, value);
        }
        return m;
    }

}
