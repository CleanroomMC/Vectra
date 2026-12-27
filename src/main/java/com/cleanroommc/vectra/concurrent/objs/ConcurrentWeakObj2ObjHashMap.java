/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.objs;

import com.cleanroommc.vectra.api.map.objs.Obj2ObjCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.api.trait.Expungeable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Generation;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.Reserved;
import com.cleanroommc.vectra.internal.Spin;
import com.cleanroommc.vectra.internal.WeakKey;
import com.cleanroommc.vectra.view.objs.Obj2ObjMapView;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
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
 * Concurrent {@link Obj2ObjMap} that holds its keys weakly, like {@link java.util.WeakHashMap}. Every operation on a
 * single key is atomic and linearizable, and readers never write. Keys are compared with {@code equals}. Keys and
 * values must not be {@code null}.
 *
 * <p>Once a key is only weakly reachable, the garbage collector may clear it, and its entry disappears from the map. An
 * equal key that is still reachable elsewhere does not keep the entry alive. Values are held strongly, so a value that
 * refers to its own key keeps the entry forever.
 *
 * <p>Each slot's weak key and value sit side by side in an {@code Object[]}, with its cached hash in an {@code int[]}.
 * A thread claims a slot with one CAS on the key, then publishes the hash. A claimed slot keeps its key until the table
 * is replaced, so a reader checks the hash and key and reads the value, with no version to confirm. Every write is
 * one CAS on the value. Removal leaves the key in place with a {@code null} value, and the same key reuses the slot
 * when it comes back.
 *
 * <p>A removed key keeps its slot and weak reference until the next resize, which copies only live entries. Inserts of
 * new keys count removed slots towards the fill limit, so a map whose keys keep changing compacts its table in place.
 *
 * <p>An insert of a key whose removed slot still refers to a different, equal instance marks that slot dead and claims
 * its own, so the new entry does not disappear with the old instance.
 *
 * <p>Growth copies entries into the next table, and threads that run into a copy help finish it in chunks. A copier
 * seals each empty slot and swaps each value for a moving marker, so writers to the old table fail their CAS and move
 * on. One thread copies each entry, so no late copy lands after writers reach the new table.
 *
 * <p>{@code size} and every write take cleared references off a queue and drop their values like {@code remove}
 * does. Until then, a cleared entry still counts toward the size, but reads skip it. A copy drops cleared entries.
 *
 * <p>Small tables give each slot a cache line of its own, so threads updating different keys do not share a line.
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
public final class ConcurrentWeakObj2ObjHashMap<K, V> implements Obj2ObjMap<K, V>, Expungeable, Concurrent {

    private static final VarHandle ENTRIES = MethodHandles.arrayElementVarHandle(Object[].class);
    private static final VarHandle WORDS = MethodHandles.arrayElementVarHandle(int[].class);
    private static final VarHandle TABLE;

    static {
        try {
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            TABLE = lookup.findVarHandle(ConcurrentWeakObj2ObjHashMap.class, "table", Slots.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    /**
     * Key of an empty slot that a copy sealed. Its hash stays {@code 0}.
     */
    private static final Object SEALED = new Object();

    /**
     * Value of a slot whose entry one thread is copying to the next table.
     */
    private static final Object MOVING = new Object();

    /**
     * Value of a slot whose entry, if any, now lives in the next table.
     */
    private static final Object MOVED = new Object();

    /**
     * Value of an absent entry whose slot holds an equal key from an earlier entry. An insert of a different instance
     * retires the slot and claims its own, so the new entry does not die with the old key. Probes pass dead slots.
     */
    private static final Object DEAD = new Object();

    /**
     * Tables up to this many slots give each slot 16 references, a cache line with compressed pointers.
     */
    private static final int SPREAD_CAPACITY = 128;
    private static final int SPREAD_SHIFT = 4;

    /**
     * Summing {@code used} reads every contended cell, so claims in a large table check the fill only when these hash
     * bits are clear, about one claim in 32. A table overshoots its fill by a few dozen slots before it grows.
     */
    private static final int FILL_SAMPLE = 31 << 24;
    private static final int FILL_SAMPLE_CAPACITY = 1 << 12;
    // Two entries per slot must fit one array
    private static final int MAX_CAPACITY = 1 << 29;

    // Returned by slot when the key belongs in the next table
    private static final int NEXT = -2;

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

    private volatile Slots table;

    private final LongAdder size = new LongAdder();
    // Absent keys held by a mapping function, which take room in the table but are not entries yet
    private final LongAdder reserved = new LongAdder();

    private final ReferenceQueue<Object> queue = new ReferenceQueue<>();

    /**
     * Creates an empty map.
     */
    public ConcurrentWeakObj2ObjHashMap() {
        table = new Slots(this, Linear.DEFAULT_CAPACITY);
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>29</sup> slots
     */
    public ConcurrentWeakObj2ObjHashMap(int expectedSize) {
        table = new Slots(this, Math.min(Linear.sparseCapacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public ConcurrentWeakObj2ObjHashMap(Obj2ObjMap<? extends K, ? extends V> map) {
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
    public V get(K key) {
        return (V) read(table, key, hash(key));
    }

    @Override
    public V getOrDefault(K key, V fallback) {
        Object v = read(table, key, hash(key));
        return v != null ? (V) v : fallback;
    }

    @Override
    public boolean containsKey(K key) {
        return read(table, key, hash(key)) != null;
    }

    @Override
    public boolean containsValue(V value) {
        return !forEachWhile((_, v) -> !v.equals(value));
    }

    @Override
    public V put(K key, V value) {
        return write(key, PUT, Objects.requireNonNull(value), null);
    }

    @Override
    public V putIfAbsent(K key, V value) {
        return write(key, PUT_IF_ABSENT, Objects.requireNonNull(value), null);
    }

    @Override
    public V remove(K key) {
        return write(key, REMOVE, null, null);
    }

    @Override
    public void clear() {
        forEach((k, _) -> remove(k));
    }

    @Override
    public V computeIfAbsent(K key, Function<? super K, ? extends V> mapping) {
        Object v = read(table, key, hash(key));
        return v != null ? (V) v : write(key, COMPUTE_IF_ABSENT, null, mapping);
    }

    @Override
    public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remapping) {
        return write(key, COMPUTE_IF_PRESENT, null, remapping);
    }

    @Override
    public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remapping) {
        return write(key, COMPUTE, null, remapping);
    }

    @Override
    public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        return write(key, MERGE, Objects.requireNonNull(value), remapping);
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
        Object[] entries = t.entries;
        int shift = t.shift;
        for (int i = 0, n = t.mask + 1; i < n; i++) {
            int b = i << shift;
            Object ref = ENTRIES.getAcquire(entries, b);
            if (ref == null || ref == SEALED) {
                continue;
            }
            Object k = ((WeakKey) ref).get();
            if (k == null) {
                continue;
            }
            Object v = ENTRIES.getAcquire(entries, b + 1);
            if (v == MOVING || v == MOVED) {
                moved(entries, b);
                v = read(t.next, k, ((WeakKey) ref).hash);
            }
            if (v instanceof Reserved held) {
                v = held.previous;
            }
            if (v != null && v != DEAD && !action.test((K) k, (V) v)) {
                return false;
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

    /**
     * Returns the value of {@code key}, or {@code null}.
     */
    private static Object read(Slots t, Object key, int hash) {
        outer:
        for (;;) {
            Object[] entries = t.entries;
            int[] hashes = t.hashes;
            int mask = t.mask;
            int shift = t.shift;
            for (int i = hash & mask, n = 0;; i = (i + 1) & mask) {
                int h = (int) WORDS.getAcquire(hashes, i);
                if (h != hash && h != 0) {

                    // Racing claims can fill a small table before it grows
                    if (++n > mask) {
                        if (t.next == null) {
                            return null;
                        }
                        t = t.next;
                        continue outer;
                    }
                    continue;
                }
                int b = i << shift;
                Object k = ENTRIES.getAcquire(entries, b);
                if (k == null) {
                    return null;
                }
                if (k != SEALED && matches(k, key)) {
                    Object v = ENTRIES.getAcquire(entries, b + 1);
                    if (v == MOVING || v == MOVED) {
                        moved(entries, b);
                        t = t.next;
                        continue outer;
                    }
                    if (v != DEAD) {
                        return v instanceof Reserved held ? held.previous : v;
                    }
                } else if (k == SEALED) {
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
            }
        }
    }

    private boolean removeEntry(K key, V value) {
        return write(key, REMOVE_IF, value, this) != null;
    }

    private V write(K key, int op, Object x, Object fn) {
        expunge();
        int hash = hash(key);
        boolean inserts = op != REMOVE && op != REMOVE_IF && op != COMPUTE_IF_PRESENT;
        Slots t = table;
        probe:
        for (;;) {
            int i = slot(t, key, hash, inserts);
            if (i < 0) {
                if (i != NEXT) {
                    return null;
                }

                // New keys enter the next table only once it is current
                t = inserts ? t.advance() : t.next;
                continue;
            }
            Object[] entries = t.entries;
            int b = i << t.shift;
            for (int spins = 0;;) {
                Object current = ENTRIES.getAcquire(entries, b + 1);
                if (current == MOVING || current == MOVED) {
                    moved(entries, b);
                    t = inserts ? t.advance() : t.next;
                    continue probe;
                }
                if (current == DEAD) {
                    continue probe;
                }
                if (current instanceof Reserved held) {
                    // A present key answers these without waiting
                    if (held.previous != null && (op == PUT_IF_ABSENT || op == COMPUTE_IF_ABSENT)) {
                        return (V) held.previous;
                    }
                    held.await(spins++);
                    continue;
                }
                boolean present = current != null;
                if (!present && inserts && !((WeakKey) ENTRIES.getAcquire(entries, b)).refersTo(key)) {
                    if (ENTRIES.compareAndSet(entries, b + 1, null, DEAD)) {
                        continue probe;
                    }
                    continue;
                }
                if (calls(op, present)) {
                    Object stored = ENTRIES.getAcquire(entries, b);
                    // Held strongly so the entry cannot be collected while the function runs
                    Object referent = ((WeakKey) stored).get();
                    if (referent == null) {
                        continue probe;
                    }
                    Reserved held = new Reserved(current);
                    if (!ENTRIES.compareAndSet(entries, b + 1, current, held)) {
                        continue;
                    }
                    return compute(t, i, key, stored, referent, hash, op, x, fn, held);
                }
                Object result = current;
                Object next;
                switch (op) {
                    case PUT -> next = x;
                    case PUT_IF_ABSENT -> {
                        if (present) {
                            return (V) current;
                        }
                        next = x;
                    }
                    // Reached only when they call nothing, the rest run compute
                    case COMPUTE_IF_ABSENT -> {
                        return (V) current;
                    }
                    case COMPUTE_IF_PRESENT -> {
                        return null;
                    }
                    case MERGE -> result = next = x;
                    case REMOVE_IF -> {
                        if (!present
                                || current != x
                                || fn == null && !((WeakKey) ENTRIES.getAcquire(entries, b)).refersTo(key)) {
                            return null;
                        }
                        next = null;
                    }
                    default -> next = null;
                }
                if (next == null && !present) {
                    return null;
                }
                if (ENTRIES.compareAndSet(entries, b + 1, current, next)) {
                    if (!present) {
                        size.increment();
                    } else if (next == null) {
                        size.decrement();
                    }
                    return (V) result;
                }
            }
        }
    }

    // Whether this write runs a caller's function
    private static boolean calls(int op, boolean present) {
        return switch (op) {
            case COMPUTE -> true;
            case COMPUTE_IF_ABSENT -> !present;
            case COMPUTE_IF_PRESENT, MERGE -> present;
            default -> false;
        };
    }

    // Runs the function with the key held, so it runs once while other writers of the key wait
    private V compute(Slots t, int i, K key, Object stored, Object referent, int hash, int op, Object x, Object fn,
            Reserved held) {
        Object current = held.previous;
        Object next = current;
        if (current == null) {
            reserved.increment();
        }
        try {
            next = switch (op) {
                case COMPUTE_IF_ABSENT -> ((Function<Object, ?>) fn).apply(key);
                case COMPUTE_IF_PRESENT -> ((BiFunction<Object, Object, ?>) fn).apply(key, current);
                case COMPUTE -> ((BiFunction<Object, Object, ?>) fn).apply(key, current);
                default -> ((BiFunction<Object, Object, ?>) fn).apply(current, x);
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
            Reference.reachabilityFence(referent);
        }
    }

    // Writes over this thread's hold, which a resize may have carried to a later table
    private void settle(Slots t, int i, Object stored, int hash, Reserved held, Object next) {
        while (!ENTRIES.compareAndSet(t.entries, (i << t.shift) + 1, held, next)) {
            // Only a resize changes a held value
            moved(t.entries, i << t.shift);
            t = t.next;
            i = hash & t.mask;
            while (ENTRIES.getAcquire(t.entries, i << t.shift) != stored) {
                i = (i + 1) & t.mask;
            }
        }
    }

    /**
     * Waits until the entry of the slot at {@code b} is no longer being copied.
     */
    private static void moved(Object[] entries, int b) {
        for (int spins = 0; ENTRIES.getAcquire(entries, b + 1) == MOVING; spins++) {
            Spin.backOff(spins);
        }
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
        Object[] entries = t.entries;
        int[] hashes = t.hashes;
        int mask = t.mask;
        int shift = t.shift;
        WeakKey ref = null;
        for (int i = hash & mask, n = 0;; i = (i + 1) & mask) {
            int h = (int) WORDS.getAcquire(hashes, i);
            if (h != hash && h != 0) {
                if (++n > mask) {
                    return full(t, inserts);
                }
                continue;
            }
            int b = i << shift;
            Object k = ENTRIES.getAcquire(entries, b);
            if (k == null) {
                if (!inserts) {
                    return -1;
                }
                if (t.next != null) {
                    if (copySlot(t, i)) {
                        t.copied(1);
                    }
                    k = ENTRIES.getAcquire(entries, b);
                } else if (ENTRIES.compareAndSet(entries, b, null, ref != null
                                ? ref
                                : (ref = new WeakKey(key, hash, queue)))) {
                    WORDS.setRelease(hashes, i, hash);
                    t.used.increment();
                    if (t == table
                            && (mask < FILL_SAMPLE_CAPACITY || (hash & FILL_SAMPLE) == 0)
                            && t.used.sum() > t.fill) {
                        t.grow();
                    }
                    return i;
                } else {
                    k = ENTRIES.getAcquire(entries, b);
                }
            }
            if (k == SEALED) {
                return NEXT;
            }
            if (matches(k, key) && ENTRIES.getAcquire(entries, b + 1) != DEAD) {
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
     * Removes the entry of every key the garbage collector cleared.
     */
    @Override
    public void expunge() {
        for (Object ref; (ref = queue.poll()) != null;) {
            evict((WeakKey) ref);
        }
    }

    /**
     * Drops the value of the slot holding {@code ref}, following the entry into the next table if a copy moved it.
     * Finds nothing if the entry was already removed or a copy dropped it.
     */
    private void evict(WeakKey ref) {
        for (Slots t = table; t != null; t = t.next) {
            Object[] entries = t.entries;
            int mask = t.mask;
            int shift = t.shift;
            int b = -1;
            for (int i = ref.hash & mask, n = 0; n <= mask; i = (i + 1) & mask,n++) {
                Object k = ENTRIES.getAcquire(entries, i << shift);
                if (k == ref) {
                    b = i << shift;
                    break;
                }
                if (k == null) {
                    return;
                }
            }
            if (b < 0) {
                continue;
            }
            for (;;) {
                Object v = ENTRIES.getAcquire(entries, b + 1);
                if (v == MOVING || v == MOVED) {
                    moved(entries, b);
                    break;
                }
                if (v == null || v == DEAD) {
                    return;
                }
                if (ENTRIES.compareAndSet(entries, b + 1, v, null)) {
                    size.decrement();
                    return;
                }
            }
        }
    }

    /**
     * Seals or copies slot {@code i}. The thread that marks an entry moving copies it alone, and others wait for it,
     * so every slot is final once a copy pass returns. Returns {@code true} if this call finished the slot.
     */
    private static boolean copySlot(Slots t, int i) {
        Object[] entries = t.entries;
        int b = i << t.shift;
        Object k = ENTRIES.getAcquire(entries, b);
        if (k == null) {
            if (ENTRIES.compareAndSet(entries, b, null, SEALED)) {
                return true;
            }
            k = ENTRIES.getAcquire(entries, b);
        }
        if (k == SEALED) {
            return false;
        }
        WeakKey ref = (WeakKey) k;
        for (;;) {
            Object v = ENTRIES.getAcquire(entries, b + 1);
            if (v == MOVED) {
                return false;
            }
            if (v == MOVING) {
                moved(entries, b);
                return false;
            }
            if (v == null || v == DEAD) {
                if (ENTRIES.compareAndSet(entries, b + 1, v, MOVED)) {
                    return true;
                }
            } else if (ref.refersTo(null)) {

                // The copy drops a cleared entry, so its queued reference finds nothing later
                if (ENTRIES.compareAndSet(entries, b + 1, v, MOVED)) {
                    t.owner.size.decrement();
                    return true;
                }
            } else if (ENTRIES.compareAndSet(entries, b + 1, v, MOVING)) {
                copyIn(t.next, ref, ref.hash, v);
                ENTRIES.setRelease(entries, b + 1, MOVED);
                return true;
            }
        }
    }

    /**
     * Places an entry in a table that takes no new keys until the copy into it finishes, and holds each key once.
     */
    private static void copyIn(Slots t, Object key, int hash, Object value) {
        Object[] entries = t.entries;
        int mask = t.mask;
        int shift = t.shift;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            int b = i << shift;
            if (ENTRIES.getAcquire(entries, b) == null && ENTRIES.compareAndSet(entries, b, null, key)) {
                ENTRIES.setRelease(entries, b + 1, value);
                WORDS.setRelease(t.hashes, i, hash);
                t.used.increment();
                return;
            }
        }
    }

    private static final class Slots extends Generation<Slots> {

        /**
         * Key then value of each slot, {@code 1 << shift} references apart. A {@code null} key marks an empty slot
         * and a {@code null} value an absent entry.
         */
        final Object[] entries;

        /**
         * Hash of each slot. A hash of {@code 0} is not yet published.
         */
        final int[] hashes;
        final int shift;
        final ConcurrentWeakObj2ObjHashMap<?, ?> owner;

        Slots(ConcurrentWeakObj2ObjHashMap<?, ?> owner, int capacity) {
            super(capacity, true);
            this.owner = owner;
            shift = capacity <= SPREAD_CAPACITY ? SPREAD_SHIFT : 1;
            entries = new Object[capacity << shift];
            hashes = new int[capacity];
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
            ConcurrentWeakObj2ObjHashMap.this.remove((K) keys[current()]);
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
