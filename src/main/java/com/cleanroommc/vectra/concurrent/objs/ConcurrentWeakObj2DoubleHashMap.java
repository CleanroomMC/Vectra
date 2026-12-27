/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.objs;

import com.cleanroommc.vectra.api.function.ObjDoublePredicate;
import com.cleanroommc.vectra.api.function.ObjDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2DoubleCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2DoubleMap;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.api.trait.Expungeable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Generation;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.Reservation;
import com.cleanroommc.vectra.internal.Spin;
import com.cleanroommc.vectra.internal.WeakKey;
import com.cleanroommc.vectra.view.objs.Obj2DoubleMapView;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.function.ObjDoubleConsumer;
import java.util.function.ToDoubleFunction;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

/**
 * Concurrent {@link Obj2DoubleMap} that holds its keys weakly, like {@link java.util.WeakHashMap}. Every operation on a
 * single key is atomic and linearizable, and readers never write. Keys are compared with {@code equals} and must not be
 * {@code null}.
 *
 * <p>Once a key is only weakly reachable, the garbage collector may clear it, and its entry disappears from the map. An
 * equal key that is still reachable elsewhere does not keep the entry alive.
 *
 * <p>Keys and their cached hashes sit in parallel arrays. A third array holds two {@code long}s per slot, the state and
 * then the value, so both share a cache line. Tables of up to 128 slots give each slot a cache line of its own. A
 * thread claims a slot with one CAS on a weak reference to the key, then publishes the hash. A claimed reference stays
 * in its slot until the table is replaced. Removal marks the entry absent, and the same key revives its slot.
 *
 * <p>{@code size} and every write take cleared references off a queue and remove their entries like {@code remove}
 * does. Until then, a cleared entry still counts toward the size, but reads skip it. Growth drops cleared entries.
 *
 * <p>An insert of a key whose removed slot still refers to a different, equal instance marks that slot dead and claims
 * its own, so the new entry does not disappear with the old instance.
 *
 * <p>A {@code long} value leaves no spare bits for slot state and the JVM has no 128-bit CAS, so each state word
 * doubles as a seqlock. A writer locks the slot with one CAS, writes the value and unlocks with a release store. A
 * reader reads the value between two reads of the state and retries if it changed.
 *
 * <p>Growth copies live entries into a larger table, and threads that run into a copy help finish it in chunks. The
 * thread that marks an entry moving copies it alone, and others that need the entry wait for it.
 *
 * <p>Updates lock the slot, then read and write it. A mapping function runs outside that lock while it holds the key.
 * The mapping functions of {@code updateAndGet}, {@code computeIfAbsent}, {@code merge} and the like run once per call.
 * Other writes to the key wait for them, and lookups still see the value from before.
 *
 * <p>{@code size}, {@code forEach}, {@code clear}, cursors and streams are weakly consistent. Cursors and streams
 * traverse a snapshot taken when they are created.
 *
 * @param <K> the key type
 */
@SuppressWarnings("unchecked")
public final class ConcurrentWeakObj2DoubleHashMap<K> implements Obj2DoubleMap<K>, Expungeable, Concurrent {

    private static final VarHandle KEYS = MethodHandles.arrayElementVarHandle(Object[].class);
    private static final VarHandle HASHES = MethodHandles.arrayElementVarHandle(int[].class);
    private static final VarHandle SLOTS = MethodHandles.arrayElementVarHandle(long[].class);
    private static final VarHandle TABLE;

    static {
        try {
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            TABLE = lookup.findVarHandle(ConcurrentWeakObj2DoubleHashMap.class, "table", Slots.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    /**
     * Slot state. Flags sit in the low bits and a version fills the rest. Every write bumps the version, which wraps
     * without reaching the flags. A state without {@code LIVE} is an absent entry.
     */
    private static final int LOCKED = 1;
    private static final int LIVE = 1 << 1;

    /**
     * One thread is copying the slot's entry to the next table.
     */
    private static final int MOVING = 1 << 2;

    /**
     * The slot's entry, if any, now lives in the next table.
     */
    private static final int MOVED = 1 << 3;
    private static final int COPYING = MOVING | MOVED;

    /**
     * An absent entry whose slot holds an equal key from an earlier entry. An insert of a different instance marks
     * the slot and claims its own, so the new entry does not die with the old key. Probes pass dead slots.
     */
    private static final int DEAD = 1 << 4;
    // A thread is running a mapping function for the key. Other writers wait, readers carry on
    private static final int BUSY = 1 << 5;
    private static final int FLAGS = (1 << 6) - 1;
    private static final int VERSION = 1 << 6;

    /**
     * Key of an empty slot that a copy sealed. Its hash stays {@code 0}.
     */
    private static final Object SEALED = new Object();

    /**
     * Tables up to this many slots give each slot's state and value a cache line of their own.
     */
    private static final int SPREAD_CAPACITY = 128;
    private static final int SPREAD_SHIFT = 3;

    /**
     * Summing {@code used} reads every contended cell, so claims in a large table check the fill only when these hash
     * bits are clear, about one claim in 32. A table overshoots its fill by a few dozen slots before it grows.
     */
    private static final int FILL_SAMPLE = 31;
    private static final int FILL_SAMPLE_CAPACITY = 1 << 12;
    // Two longs per slot must fit one array
    private static final int MAX_CAPACITY = 1 << 29;

    // Returned by slot when the key belongs in the next table
    private static final int NEXT = -2;

    private static final int PUT = 0;
    private static final int PUT_IF_ABSENT = 1;
    private static final int ADD_AND_GET = 2;
    private static final int GET_AND_ADD = 3;
    private static final int UPDATE_AND_GET = 4;
    private static final int GET_AND_UPDATE = 5;
    private static final int COMPUTE_IF_ABSENT = 6;
    private static final int COMPUTE_IF_PRESENT = 7;
    private static final int MERGE = 8;
    private static final int REMOVE = 9;

    /**
     * Removes an entry if it has the given value. Only the same key instance matches, unless {@code fn} is set.
     */
    private static final int REMOVE_IF = 10;

    private static final int KEEP = 0;
    private static final int WRITE = 1;
    private static final int DELETE = 2;

    private volatile Slots table;

    private final LongAdder size = new LongAdder();
    // Absent keys held by a mapping function, which take room in the table but are not entries yet
    private final LongAdder reserved = new LongAdder();

    private final ReferenceQueue<Object> queue = new ReferenceQueue<>();

    /**
     * Creates an empty map.
     */
    public ConcurrentWeakObj2DoubleHashMap() {
        table = new Slots(this, Linear.DEFAULT_CAPACITY);
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>29</sup> slots
     */
    public ConcurrentWeakObj2DoubleHashMap(int expectedSize) {
        table = new Slots(this, Math.min(Linear.sparseCapacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public ConcurrentWeakObj2DoubleHashMap(Obj2DoubleMap<? extends K> map) {
        this(map.size());
        putAll(map);
    }

    private static int hash(Object key) {
        return Hashing.tag(key.hashCode());
    }

    private static boolean matches(Object slot, Object key) {
        Object k = ((WeakKey) slot).get();
        return k == key || key.equals(k);
    }

    @Override
    public int size() {
        expunge();
        return (int) Math.max(0, Math.min(Integer.MAX_VALUE, size.sum()));
    }

    @Override
    public double get(K key) {
        return Double.longBitsToDouble(read(table, key, hash(key), 0, false, null));
    }

    @Override
    public double getOrDefault(K key, double fallback) {
        return Double.longBitsToDouble(read(table, key, hash(key), Double.doubleToLongBits(fallback), false, null));
    }

    @Override
    public OptionalDouble getOptional(K key) {
        long[] value = new long[1];
        return read(table, key, hash(key), 0, true, value) != 0
                ? OptionalDouble.of(Double.longBitsToDouble(value[0]))
                : OptionalDouble.empty();
    }

    @Override
    public boolean containsKey(K key) {
        return read(table, key, hash(key), 0, true, null) != 0;
    }

    @Override
    public boolean containsValue(double value) {
        return !forEachWhile((_, v) -> Double.doubleToLongBits(v) != Double.doubleToLongBits(value));
    }

    @Override
    public double put(K key, double value) {
        return Double.longBitsToDouble(write(key, PUT, Double.doubleToLongBits(value), null));
    }

    @Override
    public double putIfAbsent(K key, double value) {
        return Double.longBitsToDouble(write(key, PUT_IF_ABSENT, Double.doubleToLongBits(value), null));
    }

    @Override
    public double remove(K key) {
        return Double.longBitsToDouble(write(key, REMOVE, 0, null));
    }

    @Override
    public void clear() {
        forEach((k, _) -> remove(k));
    }

    @Override
    public double addAndGet(K key, double delta) {
        return Double.longBitsToDouble(write(key, ADD_AND_GET, Double.doubleToLongBits(delta), null));
    }

    @Override
    public double getAndAdd(K key, double delta) {
        return Double.longBitsToDouble(write(key, GET_AND_ADD, Double.doubleToLongBits(delta), null));
    }

    @Override
    public double updateAndGet(K key, DoubleUnaryOperator update) {
        return Double.longBitsToDouble(write(key, UPDATE_AND_GET, 0, update));
    }

    @Override
    public double getAndUpdate(K key, DoubleUnaryOperator update) {
        return Double.longBitsToDouble(write(key, GET_AND_UPDATE, 0, update));
    }

    @Override
    public double computeIfAbsent(K key, ToDoubleFunction<? super K> mapping) {
        return Double.longBitsToDouble(write(key, COMPUTE_IF_ABSENT, 0, mapping));
    }

    @Override
    public double computeIfPresent(K key, ObjDoubleToDoubleFunction<? super K> remapping) {
        return Double.longBitsToDouble(write(key, COMPUTE_IF_PRESENT, 0, remapping));
    }

    @Override
    public double merge(K key, double value, DoubleBinaryOperator remapping) {
        return Double.longBitsToDouble(write(key, MERGE, Double.doubleToLongBits(value), remapping));
    }

    @Override
    public void forEach(ObjDoubleConsumer<? super K> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ObjDoublePredicate<? super K> action) {
        long[] box = new long[1];
        Slots t = table.settle();
        Object[] keys = t.keys;
        long[] slots = t.slots;
        for (int i = 0; i < keys.length; i++) {
            Object k = KEYS.getAcquire(keys, i);
            if (k == null || k == SEALED) {
                continue;
            }
            Object key = ((WeakKey) k).get();
            if (key == null) {
                continue;
            }
            int s = i << t.shift;
            int state;
            long v;
            do {
                state = unlocked(slots, s);
                v = (long) SLOTS.getOpaque(slots, s | 1);
                VarHandle.loadLoadFence();
            } while ((int) (long) SLOTS.getOpaque(slots, s) != state);
            if ((state & COPYING) != 0) {
                moved(slots, s);
                if (read(t.next, key, ((WeakKey) k).hash, 0, true, box) == 0) {
                    continue;
                }
                v = box[0];
            } else if ((state & LIVE) == 0) {
                continue;
            }
            if (!action.test((K) key, Double.longBitsToDouble(v))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(ObjDoublePredicate<? super K> filter) {
        boolean[] removed = { false };
        forEach((k, v) -> {
            if (filter.test(k, v)) {
                removed[0] |= write(k, REMOVE_IF, Double.doubleToLongBits(v), null) != 0;
            }
        });
        return removed[0];
    }

    @Override
    public Stream<K> keyStream() {
        return Arrays.stream((K[]) new Cursor().keys);
    }

    @Override
    public DoubleStream valueStream() {
        return DoubleStream.of(new Cursor().values);
    }

    @Override
    public Obj2DoubleCursor<K> cursor() {
        return new Cursor();
    }

    @Override
    public Map<K, Double> asMap() {
        return new Obj2DoubleMapView<>(this, this::putBoxed, this::removeBoxed, this::removeEntry);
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

    /**
     * Returns {@code state} with its flags cleared and its version bumped.
     */
    private static int bump(int state) {
        return (state & ~FLAGS) + VERSION;
    }

    /**
     * Returns the state at {@code s} once no writer holds it.
     */
    private static int unlocked(long[] slots, int s) {
        for (int spins = 0;; spins++) {
            int state = (int) (long) SLOTS.getAcquire(slots, s);
            if ((state & LOCKED) == 0) {
                return state;
            }
            Spin.backOff(spins);
        }
    }

    /**
     * Waits until the entry of the state at {@code s} is no longer being copied.
     */
    private static void moved(long[] slots, int s) {
        for (int spins = 0; ((int) (long) SLOTS.getAcquire(slots, s) & MOVING) != 0; spins++) {
            Spin.backOff(spins);
        }
    }

    /**
     * Reads {@code key}. Returns its value, or {@code fallback} if it is absent. With {@code presence} set, returns
     * {@code 1} if it is present and {@code 0} if not, and stores the value in {@code box} if one is given.
     */
    private static long read(Slots t, Object key, int hash, long fallback, boolean presence, long[] box) {
        outer:
        for (;;) {
            Object[] keys = t.keys;
            int[] hashes = t.hashes;
            long[] slots = t.slots;
            int mask = t.mask;
            for (int i = (hash << 1) >>> t.home, n = 0;; i = (i + 1) & mask) {
                int h = (int) HASHES.getAcquire(hashes, i);
                if (h == hash || h == 0) {
                    Object k = KEYS.getAcquire(keys, i);
                    if (k == null) {
                        return presence ? 0 : fallback;
                    }
                    if (k != SEALED && matches(k, key)) {
                        int s = i << t.shift;
                        int state;
                        long value;
                        do {
                            state = unlocked(slots, s);
                            value = (long) SLOTS.getOpaque(slots, s | 1);
                            VarHandle.loadLoadFence();
                        } while ((int) (long) SLOTS.getOpaque(slots, s) != state);
                        if ((state & COPYING) != 0) {
                            moved(slots, s);
                            t = t.next;
                            continue outer;
                        }
                        if ((state & DEAD) == 0) {
                            if ((state & LIVE) == 0) {
                                return presence ? 0 : fallback;
                            }
                            if (!presence) {
                                return value;
                            }
                            if (box != null) {
                                box[0] = value;
                            }
                            return 1;
                        }
                    } else if (k == SEALED) {
                        t = t.next;
                        continue outer;
                    }
                }

                // Racing claims can fill a small table before it grows
                if (++n > mask) {
                    if (t.next == null) {
                        return presence ? 0 : fallback;
                    }
                    t = t.next;
                    continue outer;
                }
            }
        }
    }

    private Double putBoxed(K key, double value) {
        boolean[] present = new boolean[1];
        double old = Double.longBitsToDouble(write(key, PUT, Double.doubleToLongBits(value), present));
        return present[0] ? old : null;
    }

    private Double removeBoxed(K key) {
        boolean[] present = new boolean[1];
        double old = Double.longBitsToDouble(write(key, REMOVE, 0, present));
        return present[0] ? old : null;
    }

    private boolean removeEntry(K key, double value) {
        return write(key, REMOVE_IF, Double.doubleToLongBits(value), this) != 0;
    }

    private long write(K key, int op, long x, Object fn) {
        if (op >= UPDATE_AND_GET && op <= MERGE) {
            Objects.requireNonNull(fn);
        }
        expunge();
        int hash = hash(key);
        boolean inserts = op != REMOVE && op != REMOVE_IF && op != COMPUTE_IF_PRESENT;
        Slots t = table;
        probe:
        for (;;) {
            int i = slot(t, key, hash, inserts);
            if (i < 0) {
                if (i != NEXT) {
                    return 0;
                }

                // New keys enter the next table only once it is current
                t = inserts ? t.advance() : t.next;
                continue;
            }
            long[] slots = t.slots;
            int s = i << t.shift;
            for (int spins = 0;;) {
                int state;
                long value;
                boolean locked = fn == null || op == PUT || op == REMOVE;
                if (locked) {
                    state = unlocked(slots, s);
                    value = 0;
                } else {
                    do {
                        state = unlocked(slots, s);
                        value = (long) SLOTS.getOpaque(slots, s | 1);
                        VarHandle.loadLoadFence();
                    } while ((int) (long) SLOTS.getOpaque(slots, s) != state);
                }
                if ((state & COPYING) != 0) {
                    moved(slots, s);
                    t = inserts ? t.advance() : t.next;
                    continue probe;
                }
                if ((state & DEAD) != 0) {
                    continue probe;
                }
                // A present key answers these without waiting
                if ((state & BUSY) != 0 && ((state & LIVE) == 0 || op != PUT_IF_ABSENT && op != COMPUTE_IF_ABSENT)) {
                    Reservation.await(this, KEYS.getAcquire(t.keys, i), spins++);
                    continue;
                }
                boolean present = (state & LIVE) != 0;
                if (!present && !inserts) {
                    return 0;
                }
                if (!present && !((WeakKey) KEYS.getAcquire(t.keys, i)).refersTo(key)) {
                    if (SLOTS.compareAndSet(slots, s, (long) state, (long) (bump(state) | DEAD))) {
                        continue probe;
                    }
                    continue;
                }
                if (locked) {
                    if (!SLOTS.compareAndSet(slots, s, (long) state, (long) (state | LOCKED))) {
                        continue;
                    }
                    value = (long) SLOTS.getOpaque(slots, s | 1);
                }
                long current = present ? value : 0;
                if (calls(op, present)) {
                    Object stored = KEYS.getAcquire(t.keys, i);
                    // Held strongly so the entry cannot be collected while the function runs
                    Object referent = ((WeakKey) stored).get();
                    if (referent == null) {
                        continue probe;
                    }
                    if (!SLOTS.compareAndSet(slots, s, (long) state, (long) (state | BUSY))) {
                        continue;
                    }
                    return compute(t, i, key, stored, referent, hash, op, x, fn, present, current);
                }
                long result = current;
                long next = current;
                int outcome = WRITE;
                switch (op) {
                    case PUT -> next = x;
                    case PUT_IF_ABSENT -> {
                        if (present) {
                            outcome = KEEP;
                        } else {
                            next = x;
                        }
                    }
                    case ADD_AND_GET ->
                            result = next = Double.doubleToLongBits(Double.longBitsToDouble(current)
                                            + Double.longBitsToDouble(x));
                    case GET_AND_ADD ->
                            next = Double.doubleToLongBits(Double.longBitsToDouble(current)
                                            + Double.longBitsToDouble(x));
                    // Reached only when they call nothing, the rest run compute
                    case COMPUTE_IF_ABSENT, COMPUTE_IF_PRESENT -> outcome = KEEP;
                    case MERGE -> result = next = x;
                    case REMOVE_IF -> {
                        outcome = current == x && (fn != null || ((WeakKey) KEYS.getAcquire(t.keys, i)).refersTo(key))
                                ? DELETE
                                : KEEP;
                        result = outcome == DELETE ? 1 : 0;
                    }
                    default -> outcome = DELETE;
                }
                if (outcome == KEEP) {
                    if (locked) {
                        SLOTS.setRelease(slots, s, (long) state);
                    }
                    return result;
                }
                if (outcome == DELETE) {
                    if (locked) {
                        SLOTS.setRelease(slots, s, (long) bump(state));
                    } else if (!SLOTS.compareAndSet(slots, s, (long) state, (long) bump(state))) {
                        continue;
                    }
                    size.decrement();
                    if (op == REMOVE && fn != null) {
                        ((boolean[]) fn)[0] = true;
                    }
                    return result;
                }
                if (locked || SLOTS.compareAndSet(slots, s, (long) state, (long) (state | LOCKED))) {
                    commit(slots, s, bump(state) | LIVE, next);
                    if (!present) {
                        size.increment();
                    }
                    if (op == PUT && fn != null) {
                        ((boolean[]) fn)[0] = present;
                    }
                    return result;
                }
            }
        }
    }

    /**
     * Removes the entry of every key the garbage collector cleared.
     */
    @Override
    public void expunge() {
        for (Object ref; (ref = queue.poll()) != null;) {
            evict((WeakKey) ref);
        }
    }

    /**
     * Marks the entry of {@code ref} absent, following it into the next table if a copy moved it. Finds nothing if the
     * entry was already removed or dropped by a copy.
     */
    private void evict(WeakKey ref) {
        for (Slots t = table; t != null; t = t.next) {
            Object[] keys = t.keys;
            int mask = t.mask;
            int i = (ref.hash << 1) >>> t.home;
            for (int n = 0; KEYS.getAcquire(keys, i) != ref; i = (i + 1) & mask) {
                if (KEYS.getAcquire(keys, i) == null || ++n > mask) {
                    return;
                }
            }
            long[] slots = t.slots;
            int s = i << t.shift;
            for (;;) {
                int state = unlocked(slots, s);
                if ((state & COPYING) != 0) {
                    moved(slots, s);
                    break;
                }
                if ((state & LIVE) == 0) {
                    return;
                }
                if (SLOTS.compareAndSet(slots, s, (long) state, (long) bump(state))) {
                    size.decrement();
                    return;
                }
            }
        }
    }

    // Whether this write runs a caller's function
    private static boolean calls(int op, boolean present) {
        return switch (op) {
            case UPDATE_AND_GET, GET_AND_UPDATE -> true;
            case COMPUTE_IF_ABSENT -> !present;
            case COMPUTE_IF_PRESENT, MERGE -> present;
            default -> false;
        };
    }

    // Runs the function with the key held, so it runs once while other writers of the key wait
    private long compute(Slots t, int i, K key, Object stored, Object referent, int hash, int op, long x, Object fn,
            boolean present, long current) {
        int flags = present ? LIVE : 0;
        long value = current;
        if (!present) {
            reserved.increment();
        }
        Reservation reservation = Reservation.hold(this, stored);
        try {
            long next = switch (op) {
                case COMPUTE_IF_ABSENT ->
                        Double.doubleToLongBits(((ToDoubleFunction<? super K>) fn).applyAsDouble(key));
                case COMPUTE_IF_PRESENT ->
                        Double.doubleToLongBits(((ObjDoubleToDoubleFunction<? super K>) fn).applyAsDouble(key,
                                Double.longBitsToDouble(current)));
                case MERGE ->
                        Double.doubleToLongBits(((DoubleBinaryOperator) fn).applyAsDouble(
                                Double.longBitsToDouble(current), Double.longBitsToDouble(x)));
                default ->
                        Double.doubleToLongBits(((DoubleUnaryOperator) fn).applyAsDouble(
                                Double.longBitsToDouble(current)));
            };
            flags = LIVE;
            value = next;
            return op == GET_AND_UPDATE ? current : next;
        } finally {
            reservation.release();
            publish(t, i, stored, hash, flags, value);
            if (!present) {
                reserved.decrement();
                if (flags == LIVE) {
                    size.increment();
                }
            }
            Reference.reachabilityFence(referent);
        }
    }

    // Writes over this thread's hold, which a resize may have carried to a later table
    private void publish(Slots t, int i, Object stored, int hash, int flags, long value) {
        for (;;) {
            long[] slots = t.slots;
            int s = i << t.shift;
            int state = unlocked(slots, s);
            if ((state & COPYING) != 0) {
                moved(slots, s);
                t = t.next;
                i = (hash << 1) >>> t.home;
                while (KEYS.getAcquire(t.keys, i) != stored) {
                    i = (i + 1) & t.mask;
                }
            } else if (SLOTS.compareAndSet(slots, s, (long) state, (long) (state | LOCKED))) {
                commit(slots, s, bump(state) | flags, value);
                return;
            }
        }
    }

    /**
     * Writes {@code value} into a slot this thread has locked and unlocks it with {@code state}.
     */
    private static void commit(long[] slots, int s, int state, long value) {
        VarHandle.storeStoreFence();
        SLOTS.setOpaque(slots, s | 1, value);
        SLOTS.setRelease(slots, s, (long) state);
    }

    /**
     * Returns the slot holding {@code key}, claiming an empty one if {@code inserts}. Returns {@code -1} if the key
     * is absent, or {@link #NEXT} if it belongs in the next table.
     *
     * <p>A key is claimed before its hash is published, so a slot whose hash is still {@code 0} is told apart by its
     * key. Once a copy has started, the empty slot that ends the probe is sealed, so no key lands in this table after
     * the copy passed it.
     */
    private int slot(Slots t, Object key, int hash, boolean inserts) {
        Object[] keys = t.keys;
        int[] hashes = t.hashes;
        int mask = t.mask;
        WeakKey ref = null;
        for (int i = (hash << 1) >>> t.home, n = 0;; i = (i + 1) & mask) {
            int h = (int) HASHES.getAcquire(hashes, i);
            if (h != hash && h != 0) {
                if (++n > mask) {
                    return full(t, inserts);
                }
                continue;
            }
            Object k = KEYS.getAcquire(keys, i);
            if (k == null) {
                if (!inserts) {
                    return -1;
                }
                if (t.next != null) {
                    if (copySlot(t, i)) {
                        t.copied(1);
                    }
                    k = KEYS.getAcquire(keys, i);
                } else if (KEYS.compareAndSet(keys, i, null, ref != null
                                ? ref
                                : (ref = new WeakKey(key, hash, queue)))) {
                    HASHES.setRelease(hashes, i, hash);
                    t.used.increment();
                    if (t == table
                            && (mask < FILL_SAMPLE_CAPACITY || (hash & FILL_SAMPLE) == 0)
                            && t.used.sum() > t.fill) {
                        t.grow();
                    }
                    return i;
                } else {
                    k = KEYS.getAcquire(keys, i);
                }
            }
            if (k == SEALED) {
                return NEXT;
            }
            if (matches(k, key) && ((int) (long) SLOTS.getAcquire(t.slots, i << t.shift) & DEAD) == 0) {
                return i;
            }
            if (++n > mask) {
                return full(t, inserts);
            }
        }
    }

    /**
     * Handles a probe that went over the whole table without finding the key or room for it.
     */
    private static int full(Slots t, boolean inserts) {
        if (t.next != null) {
            return NEXT;
        }
        if (!inserts) {
            return -1;
        }
        t.grow();
        return NEXT;
    }

    /**
     * Seals or copies slot {@code i}. The thread that marks an entry moving copies it alone, and others wait for it,
     * so every slot is final once a copy pass returns. Returns {@code true} if this call finished the slot.
     */
    private static boolean copySlot(Slots t, int i) {
        Object[] keys = t.keys;
        Object k = KEYS.getAcquire(keys, i);
        if (k == null) {
            if (KEYS.compareAndSet(keys, i, null, SEALED)) {
                return true;
            }
            k = KEYS.getAcquire(keys, i);
        }
        if (k == SEALED) {
            return false;
        }
        WeakKey ref = (WeakKey) k;
        long[] slots = t.slots;
        int s = i << t.shift;
        for (;;) {
            int state = unlocked(slots, s);
            if ((state & MOVED) != 0) {
                return false;
            }
            if ((state & MOVING) != 0) {
                moved(slots, s);
                return false;
            }
            if ((state & (LIVE | BUSY)) == 0) {
                if (SLOTS.compareAndSet(slots, s, (long) state, (long) MOVED)) {
                    return true;
                }
            } else if (ref.refersTo(null)) {

                // The copy drops a cleared entry, so its queued reference finds nothing later
                if (SLOTS.compareAndSet(slots, s, (long) state, (long) MOVED)) {
                    t.owner.size.decrement();
                    return true;
                }
            } else if (SLOTS.compareAndSet(slots, s, (long) state, (long) (state | MOVING))) {
                copyIn(t.next, ref, ref.hash, (long) SLOTS.getAcquire(slots, s | 1), state & (LIVE | BUSY));
                SLOTS.setRelease(slots, s, (long) MOVED);
                return true;
            }
        }
    }

    /**
     * Places an entry in a table that takes no new keys until the copy into it finishes, and holds each key once.
     */
    private static void copyIn(Slots t, Object key, int hash, long value, int flags) {
        Object[] keys = t.keys;
        int mask = t.mask;
        for (int i = (hash << 1) >>> t.home;; i = (i + 1) & mask) {
            if (KEYS.getAcquire(keys, i) == null && KEYS.compareAndSet(keys, i, null, key)) {
                commit(t.slots, i << t.shift, VERSION | flags, value);
                HASHES.setRelease(t.hashes, i, hash);
                t.used.increment();
                return;
            }
        }
    }

    private static final class Slots extends Generation<Slots> {

        /**
         * A {@code null} key marks an empty slot. A hash of {@code 0} is not yet published.
         */
        final Object[] keys;
        final int[] hashes;

        /**
         * State then value of each slot, {@code 1 << shift} words apart.
         */
        final long[] slots;
        final int shift;

        /**
         * Shift that takes a slot's home from the top hash bits below the tag bit. A Fibonacci product spreads
         * keys with consecutive hash codes, such as registry names, evenly over its top bits.
         */
        final int home;
        final ConcurrentWeakObj2DoubleHashMap<?> owner;

        Slots(ConcurrentWeakObj2DoubleHashMap<?> owner, int capacity) {
            super(capacity, true);
            this.owner = owner;
            shift = capacity <= SPREAD_CAPACITY ? SPREAD_SHIFT : 1;
            home = Integer.numberOfLeadingZeros(capacity) + 1;
            keys = new Object[capacity];
            hashes = new int[capacity];
            slots = new long[capacity << shift];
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

    private final class Cursor implements Obj2DoubleCursor<K> {

        final Object[] keys;
        final double[] values;

        private int pos = -1;
        private boolean removed;

        Cursor() {
            Object[][] snapshotKeys = { new Object[Math.max(size(), 8)] };
            double[][] snapshotValues = { new double[snapshotKeys[0].length] };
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
        public double value() {
            return values[current()];
        }

        @Override
        public void value(double value) {
            int i = current();
            put((K) keys[i], value);
            values[i] = value;
        }

        @Override
        public void remove() {
            ConcurrentWeakObj2DoubleHashMap.this.remove((K) keys[current()]);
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
