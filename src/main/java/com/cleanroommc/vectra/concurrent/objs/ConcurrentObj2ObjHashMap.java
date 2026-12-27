/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.objs;

import com.cleanroommc.vectra.api.map.objs.Obj2ObjCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Generation;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.Reserved;
import com.cleanroommc.vectra.internal.Spin;
import com.cleanroommc.vectra.view.objs.Obj2ObjMapView;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * Concurrent {@link Obj2ObjMap}. Every operation on a single key is atomic and linearizable, and readers never write.
 * Keys are compared with {@code equals}. Keys and values must not be {@code null}.
 *
 * <p>Each live slot holds an immutable-key entry node in {@code slots[]} paired with a 1-byte fingerprint in
 * {@code tags[]} so probes skip non-matching slots without dereferencing entry nodes. Removal marks the entry dead,
 * writes a tombstone tag, and releases the slot to a reusable tombstone so removed keys are released immediately.
 * Inserts claim an empty or tombstone slot and confirm no equal live key exists farther along the probe chain before
 * publishing the value.
 *
 * <p>The mapping functions of {@code compute}, {@code computeIfAbsent}, {@code merge} and the like run once per call.
 * Other writes to the key wait for them, and lookups still see the value from before.
 *
 * <p>{@code size}, {@code forEach}, {@code clear}, cursors and streams are weakly consistent. Cursors and streams
 * traverse a snapshot taken when they are created.
 *
 * @param <K> the key type
 * @param <V> the value type
 */
@SuppressWarnings("unchecked")
public final class ConcurrentObj2ObjHashMap<K, V> implements Obj2ObjMap<K, V>, Concurrent {

    private static final VarHandle TAGS = MethodHandles.arrayElementVarHandle(byte[].class);
    private static final VarHandle SLOTS = MethodHandles.arrayElementVarHandle(Entry[].class);
    private static final VarHandle VALUE;
    private static final VarHandle TABLE;

    static {
        try {
            MethodHandles.Lookup l = MethodHandles.lookup();
            VALUE = l.findVarHandle(Entry.class, "value", Object.class);
            TABLE = l.findVarHandle(ConcurrentObj2ObjHashMap.class, "table", Slots.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private static final class Marker { }

    private static final Object CLAIMING = new Marker();
    private static final Object DEAD = new Marker();
    private static final Object MOVING = new Marker();
    private static final Object MOVED = new Marker();

    private static final byte EMPTY_TAG = 0;
    private static final byte TOMBSTONE_TAG = 1;
    private static final byte SEALED_EMPTY_TAG = 2;
    private static final byte SEALED_TOMBSTONE_TAG = 3;

    private static final int TOMBSTONE_HASH = 1;
    private static final int SEALED_EMPTY_HASH = 2;
    private static final int SEALED_TOMBSTONE_HASH = 3;
    private static final Entry TOMBSTONE = new Entry(TOMBSTONE_HASH, null, DEAD);
    private static final Entry SEALED_EMPTY = new Entry(SEALED_EMPTY_HASH, null, MOVED);
    private static final Entry SEALED_TOMBSTONE = new Entry(SEALED_TOMBSTONE_HASH, null, MOVED);

    private static final int SPREAD_CAPACITY = 128;
    private static final int TAG_SPREAD_SHIFT = 6;
    private static final int SLOT_SPREAD_SHIFT = 4;

    private static final int FILL_SAMPLE = 31;
    private static final int FILL_SAMPLE_CAPACITY = 1 << 12;
    private static final int MAX_CAPACITY = 1 << 30;

    private static final int PUT = 0;
    private static final int PUT_IF_ABSENT = 1;
    private static final int COMPUTE_IF_ABSENT = 2;
    private static final int COMPUTE_IF_PRESENT = 3;
    private static final int COMPUTE = 4;
    private static final int MERGE = 5;
    private static final int REMOVE = 6;

    /**
     * Removes an entry if it has the given value. Only the same key instance matches, unless {@code fn} is set.
     */
    private static final int REMOVE_IF = 7;

    private static final Object RETRY = new Object();

    volatile Slots table;

    private final LongAdder size = new LongAdder();
    // Absent keys held by a mapping function, which take room in the table but are not entries yet
    private final LongAdder reserved = new LongAdder();

    /**
     * Creates an empty map.
     */
    public ConcurrentObj2ObjHashMap() {
        table = new Slots(this, Linear.DEFAULT_CAPACITY);
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public ConcurrentObj2ObjHashMap(int expectedSize) {
        table = new Slots(this, Math.min(Linear.sparseCapacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public ConcurrentObj2ObjHashMap(Obj2ObjMap<? extends K, ? extends V> map) {
        this(map.size());
        putAll(map);
    }

    private static byte tagOf(int hash) {
        return (byte) (hash | 0x80);
    }

    @Override
    public int size() {
        return (int) Math.clamp(size.sum(), 0, Integer.MAX_VALUE);
    }

    @Override
    public V get(K key) {
        return (V) read(table, key, Hashing.tag(key.hashCode()));
    }

    @Override
    public V getOrDefault(K key, V fallback) {
        Object v = read(table, key, Hashing.tag(key.hashCode()));
        return v != null ? (V) v : fallback;
    }

    @Override
    public boolean containsKey(K key) {
        return read(table, key, Hashing.tag(key.hashCode())) != null;
    }

    @Override
    public boolean containsValue(V value) {
        return !forEachWhile((_, v) -> !v.equals(value));
    }

    @Override
    public V put(K key, V value) {
        Objects.requireNonNull(value);
        int hash = Hashing.tag(key.hashCode());
        byte tag = tagOf(hash);
        Slots t = table;
        int spins = 0;
        probe:
        for (;;) {
            byte[] tags = t.tags;
            Entry[] slots = t.slots;
            int tagShift = t.tagShift;
            int slotShift = t.slotShift;
            int mask = t.mask;
            int home = (hash << 1) >>> t.home;
            int gap = -1;
            int target = -1;
            for (int i = home, n = 0;;) {
                byte tg = (byte) TAGS.getAcquire(tags, i << tagShift);
                if (tg == EMPTY_TAG) {
                    target = i;
                    break;
                }
                if (tg == tag) {
                    Entry e = (Entry) SLOTS.getAcquire(slots, i << slotShift);
                    if (e != null && e.hash == hash) {
                        Object k = e.key;
                        if (k == key || key.equals(k)) {
                            for (;;) {
                                Object current = VALUE.getAcquire(e);
                                if (current instanceof Reserved held) {
                                    held.await(spins++);
                                    continue;
                                }
                                if (!(current instanceof Marker)) {
                                    Object seen = VALUE.compareAndExchange(e, current, value);
                                    if (seen == current) {
                                        return (V) current;
                                    }
                                    continue;
                                }
                                if (current == CLAIMING) {
                                    Spin.backOff(0);
                                    continue;
                                }
                                if (current == DEAD) {
                                    break;
                                }
                                moved(e);
                                t = t.advance();
                                continue probe;
                            }
                        }
                    }
                } else if (tg > EMPTY_TAG) {
                    if (tg == TOMBSTONE_TAG) {
                        gap = gap < 0 ? i : gap;
                    } else {
                        t = t.advance();
                        continue probe;
                    }
                }
                if (++n > mask) {
                    if (t.next != null) {
                        t = t.advance();
                        continue probe;
                    }
                    break;
                }
                i = (i + 1) & mask;
            }
            if (t.next != null) {
                t = t.advance();
                continue;
            }
            if (claimAndPublish(t, key, hash, tag, value, home, gap, target) >= 0) {
                return null;
            }
            t = t.next != null ? t.advance() : table;
        }
    }

    @Override
    public V putIfAbsent(K key, V value) {
        return write(key, PUT_IF_ABSENT, Objects.requireNonNull(value), null);
    }

    @Override
    public V remove(K key) {
        int hash = Hashing.tag(key.hashCode());
        byte tag = tagOf(hash);
        Slots t = table;
        int spins = 0;
        probe:
        for (;;) {
            byte[] tags = t.tags;
            Entry[] slots = t.slots;
            int tagShift = t.tagShift;
            int slotShift = t.slotShift;
            int mask = t.mask;
            for (int i = (hash << 1) >>> t.home, n = 0;;) {
                byte tg = (byte) TAGS.getAcquire(tags, i << tagShift);
                if (tg == EMPTY_TAG) {
                    return null;
                }
                if (tg == tag) {
                    Entry e = (Entry) SLOTS.getAcquire(slots, i << slotShift);
                    if (e != null && e.hash == hash) {
                        Object k = e.key;
                        if (k == key || key.equals(k)) {
                            for (;;) {
                                Object current = VALUE.getAcquire(e);
                                if (current instanceof Reserved held) {
                                    held.await(spins++);
                                    continue;
                                }
                                if (!(current instanceof Marker)) {
                                    Object seen = VALUE.compareAndExchange(e, current, DEAD);
                                    if (seen == current) {
                                        TAGS.setRelease(tags, i << tagShift, TOMBSTONE_TAG);
                                        SLOTS.setRelease(slots, i << slotShift, TOMBSTONE);
                                        size.decrement();
                                        return (V) current;
                                    }
                                    continue;
                                }
                                if (current == CLAIMING) {
                                    Spin.backOff(0);
                                    continue;
                                }
                                if (current == DEAD) {
                                    break;
                                }
                                moved(e);
                                t = t.next;
                                continue probe;
                            }
                        }
                    }
                } else if (tg == SEALED_EMPTY_TAG) {
                    t = t.next;
                    continue probe;
                }
                if (++n > mask) {
                    if (t.next == null) {
                        return null;
                    }
                    t = t.next;
                    continue probe;
                }
                i = (i + 1) & mask;
            }
        }
    }

    @Override
    public void clear() {
        forEach((k, _) -> remove(k));
    }

    @Override
    public V computeIfAbsent(K key, Function<? super K, ? extends V> mapping) {
        Objects.requireNonNull(mapping);
        Object v = read(table, key, Hashing.tag(key.hashCode()));
        return v != null ? (V) v : write(key, COMPUTE_IF_ABSENT, null, mapping);
    }

    @Override
    public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(remapping);
        return write(key, COMPUTE_IF_PRESENT, null, remapping);
    }

    @Override
    public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(remapping);
        return write(key, COMPUTE, null, remapping);
    }

    @Override
    public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(value);
        Objects.requireNonNull(remapping);
        int hash = Hashing.tag(key.hashCode());
        byte tag = tagOf(hash);
        Slots t = table;
        int spins = 0;
        probe:
        for (;;) {
            byte[] tags = t.tags;
            Entry[] slots = t.slots;
            int tagShift = t.tagShift;
            int slotShift = t.slotShift;
            int mask = t.mask;
            int home = (hash << 1) >>> t.home;
            int gap = -1;
            int target = -1;
            for (int i = home, n = 0;;) {
                byte tg = (byte) TAGS.getAcquire(tags, i << tagShift);
                if (tg == EMPTY_TAG) {
                    target = i;
                    break;
                }
                if (tg == tag) {
                    Entry e = (Entry) SLOTS.getAcquire(slots, i << slotShift);
                    if (e != null && e.hash == hash) {
                        Object k = e.key;
                        if (k == key || key.equals(k)) {
                            for (;;) {
                                Object current = VALUE.getAcquire(e);
                                if (current instanceof Reserved held) {
                                    held.await(spins++);
                                    continue;
                                }
                                if (!(current instanceof Marker)) {
                                    Reserved held = new Reserved(current);
                                    if (!VALUE.compareAndSet(e, current, held)) {
                                        continue;
                                    }
                                    return compute(t, i, key, k, hash, MERGE, value, remapping, held);
                                }
                                if (current == CLAIMING) {
                                    Spin.backOff(0);
                                    continue;
                                }
                                if (current == DEAD) {
                                    break;
                                }
                                moved(e);
                                t = t.advance();
                                continue probe;
                            }
                        }
                    }
                } else if (tg > EMPTY_TAG) {
                    if (tg == TOMBSTONE_TAG) {
                        gap = gap < 0 ? i : gap;
                    } else {
                        t = t.advance();
                        continue probe;
                    }
                }
                if (++n > mask) {
                    if (t.next != null) {
                        t = t.advance();
                        continue probe;
                    }
                    break;
                }
                i = (i + 1) & mask;
            }
            if (t.next != null) {
                t = t.advance();
                continue;
            }
            if (claimAndPublish(t, key, hash, tag, value, home, gap, target) >= 0) {
                return value;
            }
            t = t.next != null ? t.advance() : table;
        }
    }

    @Override
    public void forEach(BiConsumer<? super K, ? super V> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(BiPredicate<? super K, ? super V> action) {
        Slots t = table.settle();
        Entry[] slots = t.slots;
        int slotShift = t.slotShift;
        for (int i = 0, n = t.mask + 1; i < n; i++) {
            Entry e = (Entry) SLOTS.getAcquire(slots, i << slotShift);
            if (e == null || e == TOMBSTONE || e == SEALED_EMPTY || e == SEALED_TOMBSTONE) {
                continue;
            }
            Object v = VALUE.getAcquire(e);
            if (v instanceof Reserved held) {
                v = held.previous;
            }
            if (!(v instanceof Marker)) {
                if (v != null && !action.test((K) e.key, (V) v)) {
                    return false;
                }
            } else if (v == MOVING || v == MOVED) {
                moved(e);
                Object mv = read(t.next, e.key, e.hash);
                if (mv != null && !action.test((K) e.key, (V) mv)) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(BiPredicate<? super K, ? super V> filter) {
        boolean[] removed = { false };
        forEach((k, v) -> {
            if (filter.test(k, v)) {
                removed[0] |= write(k, REMOVE_IF, v, null) != null;
            }
        });
        return removed[0];
    }

    @Override
    public Stream<K> keyStream() {
        return Arrays.stream((K[]) new Cursor().keys);
    }

    @Override
    public Stream<V> valueStream() {
        return Arrays.stream((V[]) new Cursor().values);
    }

    @Override
    public Obj2ObjCursor<K, V> cursor() {
        return new Cursor();
    }

    @Override
    public Map<K, V> asMap() {
        return new Obj2ObjMapView<>(this, this::removeEntry);
    }

    @Override
    public boolean equals(Object o) {
        return Contracts.equals(this, o);
    }

    @Override
    public int hashCode() {
        return Contracts.hashCode(this);
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private static Object read(Slots t, Object key, int hash) {
        byte tag = tagOf(hash);
        outer:
        for (;;) {
            byte[] tags = t.tags;
            Entry[] slots = t.slots;
            int tagShift = t.tagShift;
            int slotShift = t.slotShift;
            int mask = t.mask;
            for (int i = (hash << 1) >>> t.home, n = 0;;) {
                byte tg = (byte) TAGS.getAcquire(tags, i << tagShift);
                if (tg == EMPTY_TAG) {
                    return null;
                }
                if (tg == tag) {
                    Entry e = (Entry) SLOTS.getAcquire(slots, i << slotShift);
                    if (e != null && e.hash == hash) {
                        Object k = e.key;
                        if (k == key || key.equals(k)) {
                            Object v = VALUE.getAcquire(e);
                            if (!(v instanceof Marker)) {
                                return v instanceof Reserved held ? held.previous : v;
                            }
                            if (v == MOVING || v == MOVED) {
                                moved(e);
                                t = t.next;
                                continue outer;
                            }
                        }
                    }
                } else if (tg == SEALED_EMPTY_TAG) {
                    t = t.next;
                    continue outer;
                }
                if (++n > mask) {
                    if (t.next == null) {
                        return null;
                    }
                    t = t.next;
                    continue outer;
                }
                i = (i + 1) & mask;
            }
        }
    }

    private boolean removeEntry(K key, V value) {
        return write(key, REMOVE_IF, value, this) != null;
    }

    private V write(K key, int op, Object x, Object fn) {
        int hash = Hashing.tag(key.hashCode());
        byte tag = tagOf(hash);
        boolean inserts = op != REMOVE && op != REMOVE_IF && op != COMPUTE_IF_PRESENT;
        Slots t = table;
        int spins = 0;
        probe:
        for (;;) {
            byte[] tags = t.tags;
            Entry[] slots = t.slots;
            int tagShift = t.tagShift;
            int slotShift = t.slotShift;
            int mask = t.mask;
            int home = (hash << 1) >>> t.home;
            int gap = -1;
            int target = -1;
            for (int i = home, n = 0;;) {
                byte tg = (byte) TAGS.getAcquire(tags, i << tagShift);
                if (tg == EMPTY_TAG) {
                    target = i;
                    break;
                }
                if (tg == tag) {
                    Entry e = (Entry) SLOTS.getAcquire(slots, i << slotShift);
                    if (e != null && e.hash == hash) {
                        Object k = e.key;
                        if (k == key || key.equals(k)) {
                            for (;;) {
                                Object current = VALUE.getAcquire(e);
                                if (current instanceof Reserved held) {
                                    // A present key answers these without waiting
                                    if (held.previous != null && (op == PUT_IF_ABSENT || op == COMPUTE_IF_ABSENT)) {
                                        return (V) held.previous;
                                    }
                                    held.await(spins++);
                                    continue;
                                }
                                if (!(current instanceof Marker)) {
                                    if (op == PUT_IF_ABSENT || op == COMPUTE_IF_ABSENT) {
                                        return (V) current;
                                    }
                                    if (op == REMOVE_IF && (current != x || fn == null && k != key)) {
                                        return null;
                                    }
                                    if (op == COMPUTE_IF_PRESENT || op == COMPUTE || op == MERGE) {
                                        Reserved held = new Reserved(current);
                                        if (!VALUE.compareAndSet(e, current, held)) {
                                            continue;
                                        }
                                        return compute(t, i, key, k, hash, op, x, fn, held);
                                    }
                                    Object next = op == PUT ? x : null;
                                    Object targetVal = next == null ? DEAD : next;
                                    Object seen = VALUE.compareAndExchange(e, current, targetVal);
                                    if (seen == current) {
                                        if (next == null) {
                                            TAGS.setRelease(tags, i << tagShift, TOMBSTONE_TAG);
                                            SLOTS.setRelease(slots, i << slotShift, TOMBSTONE);
                                            size.decrement();
                                        }
                                        return (V) current;
                                    }
                                    continue;
                                }
                                if (current == CLAIMING) {
                                    Spin.backOff(0);
                                    continue;
                                }
                                if (current == DEAD) {
                                    break;
                                }
                                moved(e);
                                t = inserts ? t.advance() : t.next;
                                continue probe;
                            }
                        }
                    }
                } else if (tg == TOMBSTONE_TAG) {
                    gap = gap < 0 ? i : gap;
                } else if (tg == SEALED_EMPTY_TAG) {
                    t = inserts ? t.advance() : t.next;
                    continue probe;
                } else if (tg == SEALED_TOMBSTONE_TAG && inserts) {
                    t = t.advance();
                    continue probe;
                }
                if (++n > mask) {
                    if (t.next != null) {
                        t = inserts ? t.advance() : t.next;
                        continue probe;
                    }
                    break;
                }
                i = (i + 1) & mask;
            }
            if (!inserts) {
                return null;
            }
            if (t.next != null) {
                t = t.advance();
                continue;
            }
            Object inserted = insert(t, key, hash, tag, op, x, fn, home, gap, target);
            if (inserted != RETRY) {
                return (V) inserted;
            }
            t = t.next != null ? t.advance() : table;
        }
    }

    private Object insert(Slots t, K key, int hash, byte tag, int op, Object x, Object fn, int home, int gap,
            int target) {
        Object next;
        Object result = null;
        switch (op) {
            case PUT, PUT_IF_ABSENT -> next = x;
            case MERGE -> result = next = x;
            case COMPUTE_IF_ABSENT, COMPUTE -> {
                Reserved held = new Reserved(null);
                int slot = claimAndPublish(t, key, hash, tag, held, home, gap, target);
                return slot < 0 ? RETRY : compute(t, slot, key, key, hash, op, x, fn, held);
            }
            default -> {
                return null;
            }
        }
        if (next == null) {
            return null;
        }
        return claimAndPublish(t, key, hash, tag, next, home, gap, target) >= 0 ? result : RETRY;
    }

    private int claimAndPublish(Slots t, K key, int hash, byte tag, Object value, int home, int gap, int target) {
        byte[] tags = t.tags;
        Entry[] slots = t.slots;
        int tagShift = t.tagShift;
        int slotShift = t.slotShift;
        int mask = t.mask;
        // A never-used home slot cannot have any entry with the same hash past it.
        if (gap < 0 && target == home) {
            Entry e = new Entry(hash, key, value);
            if (!SLOTS.compareAndSet(slots, home << slotShift, null, e)) {
                return -1;
            }
            TAGS.setRelease(tags, home << tagShift, tag);
            (value instanceof Reserved ? reserved : size).increment();
            t.used.increment();
            maybeGrow(t, hash);
            return home;
        }
        int claimSlot = gap >= 0 ? gap : target;
        if (claimSlot < 0) {
            t.advance();
            return -1;
        }
        boolean fresh = gap < 0;
        Entry expected = fresh ? null : TOMBSTONE;
        Entry claim = new Entry(hash, key, CLAIMING);
        if (!SLOTS.compareAndSet(slots, claimSlot << slotShift, expected, claim)) {
            return -1;
        }
        // Volatile tag write pairs with the probe scan below so concurrent claims for equal keys see each other.
        TAGS.setVolatile(tags, claimSlot << tagShift, tag);
        if (fresh) {
            t.used.increment();
        }
        boolean atHome = claimSlot == home;
        boolean ok = true;
        if (t.next != null) {
            ok = false;
        } else if (atHome) {
            int nextSlot = (home + 1) & mask;
            byte first = (byte) TAGS.getAcquire(tags, nextSlot << tagShift);
            if (first != EMPTY_TAG) {
                for (int i = nextSlot, n = 1;;) {
                    byte tg = i == nextSlot ? first : (byte) TAGS.getAcquire(tags, i << tagShift);
                    if (tg == EMPTY_TAG) {
                        break;
                    }
                    if (tg == tag) {
                        Entry other = (Entry) SLOTS.getAcquire(slots, i << slotShift);
                        if (other != null && other.hash == hash) {
                            Object okKey = other.key;
                            if (okKey == key || key.equals(okKey)) {
                                Object ov = VALUE.getAcquire(other);
                                if (ov == CLAIMING) {
                                    if (!VALUE.compareAndSet(other, CLAIMING, DEAD)) {
                                        continue;
                                    }
                                    TAGS.setRelease(tags, i << tagShift, TOMBSTONE_TAG);
                                    SLOTS.setRelease(slots, i << slotShift, TOMBSTONE);
                                } else if (ov != DEAD) {
                                    ok = false;
                                    break;
                                }
                            }
                        }
                    } else if (tg >= SEALED_EMPTY_TAG) {
                        ok = false;
                        break;
                    }
                    if (++n > mask) {
                        break;
                    }
                    i = (i + 1) & mask;
                }
            }
        } else {
            int selfDist = (claimSlot - home) & mask;
            for (int i = home, n = 0;;) {
                if (i != claimSlot) {
                    byte tg = (byte) TAGS.getAcquire(tags, i << tagShift);
                    if (tg == EMPTY_TAG) {
                        break;
                    }
                    if (tg == tag) {
                        Entry other = (Entry) SLOTS.getAcquire(slots, i << slotShift);
                        if (other != null && other.hash == hash) {
                            Object okKey = other.key;
                            if (okKey == key || key.equals(okKey)) {
                                Object ov = VALUE.getAcquire(other);
                                if (ov == CLAIMING) {
                                    int otherDist = (i - home) & mask;
                                    if (otherDist < selfDist) {
                                        ok = false;
                                        break;
                                    }
                                    if (!VALUE.compareAndSet(other, CLAIMING, DEAD)) {
                                        continue;
                                    }
                                    TAGS.setRelease(tags, i << tagShift, TOMBSTONE_TAG);
                                    SLOTS.setRelease(slots, i << slotShift, TOMBSTONE);
                                } else if (ov != DEAD) {
                                    ok = false;
                                    break;
                                }
                            }
                        }
                    } else if (tg >= SEALED_EMPTY_TAG) {
                        ok = false;
                        break;
                    }
                }
                if (++n > mask) {
                    break;
                }
                i = (i + 1) & mask;
            }
        }
        if (ok) {
            if (atHome) {
                VALUE.setRelease(claim, value);
                (value instanceof Reserved ? reserved : size).increment();
                if (fresh) {
                    maybeGrow(t, hash);
                }
                return claimSlot;
            }
            if (VALUE.compareAndSet(claim, CLAIMING, value)) {
                (value instanceof Reserved ? reserved : size).increment();
                if (fresh) {
                    maybeGrow(t, hash);
                }
                return claimSlot;
            }
        }
        if (VALUE.compareAndSet(claim, CLAIMING, DEAD)) {
            TAGS.setRelease(tags, claimSlot << tagShift, TOMBSTONE_TAG);
            SLOTS.setRelease(slots, claimSlot << slotShift, TOMBSTONE);
        }
        return -1;
    }

    // Runs the function with the key held, so it runs once while other writers of the key wait
    private V compute(Slots t, int i, K key, Object stored, int hash, int op, Object x, Object fn, Reserved held) {
        Object current = held.previous;
        Object next = current;
        try {
            next = switch (op) {
                case COMPUTE_IF_ABSENT -> ((Function<Object, ?>) fn).apply(key);
                case MERGE -> ((BiFunction<Object, Object, ?>) fn).apply(current, x);
                default -> ((BiFunction<Object, Object, ?>) fn).apply(key, current);
            };
            return (V) next;
        } finally {
            settle(t, i, stored, hash, held, next);
            if (current == null) {
                reserved.decrement();
                if (next != null) {
                    size.increment();
                }
            } else if (next == null) {
                size.decrement();
            }
        }
    }

    // Ends this thread's hold with next, or without an entry when next is null. A resize may have moved the hold
    private void settle(Slots t, int i, Object stored, int hash, Reserved held, Object next) {
        for (;;) {
            Entry e = (Entry) SLOTS.getAcquire(t.slots, i << t.slotShift);
            if (VALUE.compareAndSet(e, held, next == null ? DEAD : next)) {
                if (next == null) {
                    TAGS.setRelease(t.tags, i << t.tagShift, TOMBSTONE_TAG);
                    SLOTS.setRelease(t.slots, i << t.slotShift, TOMBSTONE);
                }
                return;
            }
            // Only a resize changes a held value
            moved(e);
            t = t.next;
            i = held(t, stored, hash);
        }
    }

    // The slot a resize copied this thread's hold to
    private static int held(Slots t, Object stored, int hash) {
        for (int i = (hash << 1) >>> t.home;; i = (i + 1) & t.mask) {
            Entry e = (Entry) SLOTS.getAcquire(t.slots, i << t.slotShift);
            if (e != null && e.key == stored) {
                Object v = VALUE.getAcquire(e);
                if (v != CLAIMING && v != DEAD) {
                    return i;
                }
            }
        }
    }

    private void maybeGrow(Slots t, int hash) {
        int mask = t.mask;
        if (t != table || (mask >= FILL_SAMPLE_CAPACITY && (hash & FILL_SAMPLE) != 0)) {
            return;
        }
        long used = t.used.sum();
        if (used > t.fill) {
            t.grow();
            return;
        }
        if (mask >= Linear.SPARSE_CAPACITY) {
            long live = Math.max(0L, size.sum() + reserved.sum());
            long limit = Math.max((long) (mask + 1) >>> 2, live * 3);
            if (used > limit) {
                t.grow();
            }
        }
    }

    private static void moved(Entry e) {
        for (int spins = 0; VALUE.getAcquire(e) == MOVING; spins++) {
            Spin.backOff(spins);
        }
    }

    private static boolean copySlot(Slots t, int i) {
        byte[] tags = t.tags;
        Entry[] slots = t.slots;
        int tagShift = t.tagShift;
        int slotShift = t.slotShift;
        for (int spins = 0;;) {
            Entry e = (Entry) SLOTS.getAcquire(slots, i << slotShift);
            if (e == SEALED_EMPTY || e == SEALED_TOMBSTONE) {
                return false;
            }
            if (e == null) {
                if (SLOTS.compareAndSet(slots, i << slotShift, null, SEALED_EMPTY)) {
                    TAGS.setRelease(tags, i << tagShift, SEALED_EMPTY_TAG);
                    return true;
                }
                continue;
            }
            if (e == TOMBSTONE) {
                if (SLOTS.compareAndSet(slots, i << slotShift, TOMBSTONE, SEALED_TOMBSTONE)) {
                    TAGS.setRelease(tags, i << tagShift, SEALED_TOMBSTONE_TAG);
                    return true;
                }
                continue;
            }
            Object v = VALUE.getAcquire(e);
            if (v == MOVED) {
                return false;
            }
            if (v == MOVING) {
                moved(e);
                return false;
            }
            if (v == DEAD) {
                Spin.backOff(spins++);
                continue;
            }
            if (v == CLAIMING) {
                // Home claims commit with setRelease, so wait for them instead of racing on VALUE.
                if (((e.hash << 1) >>> t.home) == i) {
                    Spin.backOff(spins++);
                    continue;
                }
                if (VALUE.compareAndSet(e, CLAIMING, DEAD)) {
                    TAGS.setRelease(tags, i << tagShift, SEALED_TOMBSTONE_TAG);
                    SLOTS.setRelease(slots, i << slotShift, SEALED_TOMBSTONE);
                    return true;
                }
                continue;
            }
            if (VALUE.compareAndSet(e, v, MOVING)) {
                copyIn(t.next, new Entry(e.hash, e.key, v));
                VALUE.setRelease(e, MOVED);
                return true;
            }
        }
    }

    private static void copyIn(Slots t, Entry e) {
        byte[] tags = t.tags;
        Entry[] slots = t.slots;
        int tagShift = t.tagShift;
        int slotShift = t.slotShift;
        int mask = t.mask;
        byte tag = tagOf(e.hash);
        for (int i = (e.hash << 1) >>> t.home;; i = (i + 1) & mask) {
            if (SLOTS.getAcquire(slots, i << slotShift) == null
                    && SLOTS.compareAndSet(slots, i << slotShift, null, e)) {
                TAGS.setRelease(tags, i << tagShift, tag);
                t.used.increment();
                return;
            }
            // Wait until the occupying copier publishes its tag so readers never see EMPTY_TAG ahead of a later slot.
            while ((byte) TAGS.getAcquire(tags, i << tagShift) == EMPTY_TAG) {
                Spin.backOff(0);
            }
        }
    }

    static final class Entry {

        final int hash;
        final Object key;

        volatile Object value;

        Entry(int hash, Object key, Object value) {
            this.hash = hash;
            this.key = key;
            this.value = value;
        }

    }

    static final class Slots extends Generation<Slots> {

        /**
         * One tag and one entry per slot. Small tables space both 64 bytes apart, so threads that change neighbouring
         * slots do not share a cache line.
         */
        final byte[] tags;
        final Entry[] slots;
        final int tagShift;
        final int slotShift;
        final int home;
        final ConcurrentObj2ObjHashMap<?, ?> owner;

        Slots(ConcurrentObj2ObjHashMap<?, ?> owner, int capacity) {
            super(capacity, true);
            this.owner = owner;
            home = Integer.numberOfLeadingZeros(capacity) + 1;
            tagShift = capacity <= SPREAD_CAPACITY ? TAG_SPREAD_SHIFT : 0;
            slotShift = capacity <= SPREAD_CAPACITY ? SLOT_SPREAD_SHIFT : 0;
            tags = new byte[capacity << tagShift];
            slots = new Entry[capacity << slotShift];
        }

        @Override
        protected Slots current() {
            return owner.table;
        }

        @Override
        protected void promote() {
            TABLE.compareAndSet(owner, this, next);
        }

        @Override
        protected Slots create(int capacity) {
            return new Slots(owner, capacity);
        }

        @Override
        protected int copyRange(int start, int end) {
            int done = 0;
            for (int i = start; i < end; i++) {
                if (copySlot(this, i)) {
                    done++;
                }
            }
            return done;
        }

        @Override
        protected long live() {
            return owner.size.sum() + owner.reserved.sum();
        }

        @Override
        protected int maxCapacity() {
            return MAX_CAPACITY;
        }

    }

    private final class Cursor implements Obj2ObjCursor<K, V> {

        final Object[] keys;
        final Object[] values;

        private int pos = -1;
        private boolean removed;

        Cursor() {
            Object[][] snapshotKeys = { new Object[Math.max(size(), 8)] };
            Object[][] snapshotValues = { new Object[snapshotKeys[0].length] };
            int[] n = { 0 };
            forEach((k, v) -> {
                if (n[0] == snapshotKeys[0].length) {
                    snapshotKeys[0] = Arrays.copyOf(snapshotKeys[0], n[0] << 1);
                    snapshotValues[0] = Arrays.copyOf(snapshotValues[0], n[0] << 1);
                }
                snapshotKeys[0][n[0]] = k;
                snapshotValues[0][n[0]++] = v;
            });
            keys = Arrays.copyOf(snapshotKeys[0], n[0]);
            values = Arrays.copyOf(snapshotValues[0], n[0]);
        }

        @Override
        public boolean hasNext() {
            return pos + 1 < keys.length;
        }

        @Override
        public void next() {
            if (pos + 1 >= keys.length) {
                throw new NoSuchElementException();
            }
            pos++;
            removed = false;
        }

        @Override
        public K key() {
            return (K) keys[current()];
        }

        @Override
        public V value() {
            return (V) values[current()];
        }

        @Override
        public void value(V value) {
            int i = current();
            put((K) keys[i], value);
            values[i] = value;
        }

        @Override
        public void remove() {
            ConcurrentObj2ObjHashMap.this.remove((K) keys[current()]);
            removed = true;
        }

        private int current() {
            if (pos < 0 || removed) {
                throw new IllegalStateException();
            }
            return pos;
        }

    }

}
