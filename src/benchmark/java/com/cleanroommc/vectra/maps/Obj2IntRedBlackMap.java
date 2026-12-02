/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.maps;

import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.TreeLinks;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;
import java.util.function.ObjIntConsumer;

@SuppressWarnings("unchecked")
final class Obj2IntRedBlackMap<K> {

    private static final long[] NO_COLORS = new long[1];

    private final Comparator<? super K> comparator;

    private Object[] keys;
    private int[] values;

    private int[] kids;
    private int[] parents;
    private int[] links = SharedArrays.INTS_2;
    private long[] red;
    private int root;
    private int size;
    private int top;
    private int free;

    Obj2IntRedBlackMap() {
        this((Comparator<? super K>) null);
    }

    Obj2IntRedBlackMap(Comparator<? super K> comparator) {
        this.comparator = comparator;
        keys = SharedArrays.OBJS_1;
        values = SharedArrays.INTS_1;
        kids = SharedArrays.INTS_2;
        parents = SharedArrays.INTS_1;
        red = NO_COLORS;
    }

    int get(K key) {
        int node = find(key);
        return node < 0 ? 0 : values[node];
    }

    int put(K key, int value) {
        int node = locate(key);
        if (node >= 0) {
            int old = values[node];
            values[node] = value;
            return old;
        }
        insert(~node, key, value);
        return 0;
    }

    int remove(K key) {
        int node = find(key);
        if (node < 0) {
            return 0;
        }
        int old = values[node];
        eraseAt(node);
        return old;
    }

    void forEach(ObjIntConsumer<? super K> action) {
        for (int n = firstNode(); n != 0; n = successor(n)) {
            action.accept((K) keys[n], values[n]);
        }
    }

    K floorKey(K key) {
        int node = floorNode(key, true);
        return node == 0 ? null : (K) keys[node];
    }

    private int compare(Object a, Object b) {
        return comparator == null ? ((Comparable<Object>) a).compareTo(b) : comparator.compare((K) a, (K) b);
    }

    private int find(K key) {
        Object[] keys = this.keys;
        int[] kids = this.kids;
        int n = root;
        Comparable<Object> natural = comparator == null && n != 0 ? (Comparable<Object>) key : null;
        while (n != 0) {
            int c = natural != null ? natural.compareTo(keys[n]) : comparator.compare(key, (K) keys[n]);
            if (c == 0) {
                return n;
            }
            n = kids[(n << 1) | (c >>> 31 ^ 1)];
        }
        return -1;
    }

    private int locate(K key) {
        Objects.requireNonNull(key);
        Object[] keys = this.keys;
        int[] kids = this.kids;
        int n = root;
        Comparable<Object> natural = comparator == null && n != 0 ? (Comparable<Object>) key : null;
        int slot = 0;
        while (n != 0) {
            int c = natural != null ? natural.compareTo(keys[n]) : comparator.compare(key, (K) keys[n]);
            if (c == 0) {
                return n;
            }
            slot = (n << 1) | (c >>> 31 ^ 1);
            n = kids[slot];
        }
        return ~slot;
    }

    private void insert(int slot, K key, int value) {
        int node = allocate();
        keys[node] = key;
        values[node] = value;
        link(slot, node);
    }

    private void eraseAt(int node) {
        unlink(node);
    }

    private int floorNode(Object key, boolean inclusive) {
        int n = root;
        int best = 0;
        while (n != 0) {
            int c = compare(key, keys[n]);
            if (c == 0 && inclusive) {
                return n;
            }
            if (c > 0) {
                best = n;
                n = kids[(n << 1) | 1];
            } else {
                n = kids[n << 1];
            }
        }
        return best;
    }

    private int firstNode() {
        return links[1];
    }

    private int successor(int n) {
        return links[(n << 1) | 1];
    }

    private int allocate() {
        int node = free;
        if (node != 0) {
            free = kids[node << 1];
            return node;
        }
        node = ++top;
        if (node == keys.length) {
            if (node == 1 << 29) {
                top--;
                throw new IllegalStateException("Map too large");
            }
            // Slot zero is NIL. Leave room for a full power of two of live nodes.
            int capacity = node == 1 ? 17 : Math.min(1 << 29, (node << 1) - 1);
            keys = Arrays.copyOf(keys, capacity);
            values = Arrays.copyOf(values, capacity);
            kids = Arrays.copyOf(kids, capacity << 1);
            links = Arrays.copyOf(links, capacity << 1);
            parents = Arrays.copyOf(parents, capacity);
            red = Arrays.copyOf(red, Bits.words(capacity));
        }
        return node;
    }

    private void link(int slot, int node) {
        TreeLinks.insert(links, slot, node);
        int[] kids = this.kids;
        kids[node << 1] = 0;
        kids[(node << 1) | 1] = 0;
        Bits.set(red, node, true);
        if (slot == 0) {
            parents[node] = 0;
            root = node;
        } else {
            parents[node] = slot >>> 1;
            kids[slot] = node;
        }
        size++;
        fixAfterInsert(node);
    }

    private void fixAfterInsert(int z) {
        int[] kids = this.kids;
        int[] parents = this.parents;
        long[] red = this.red;
        while (Bits.get(red, parents[z])) {
            int p = parents[z];
            int g = parents[p];
            if (p == kids[g << 1]) {
                int y = kids[(g << 1) | 1];
                if (Bits.get(red, y)) {
                    Bits.set(red, p, false);
                    Bits.set(red, y, false);
                    Bits.set(red, g, true);
                    z = g;
                } else {
                    if (z == kids[(p << 1) | 1]) {
                        z = p;
                        rotateLeft(z);
                        p = parents[z];
                        g = parents[p];
                    }
                    Bits.set(red, p, false);
                    Bits.set(red, g, true);
                    rotateRight(g);
                }
            } else {
                int y = kids[g << 1];
                if (Bits.get(red, y)) {
                    Bits.set(red, p, false);
                    Bits.set(red, y, false);
                    Bits.set(red, g, true);
                    z = g;
                } else {
                    if (z == kids[p << 1]) {
                        z = p;
                        rotateRight(z);
                        p = parents[z];
                        g = parents[p];
                    }
                    Bits.set(red, p, false);
                    Bits.set(red, g, true);
                    rotateLeft(g);
                }
            }
        }
        Bits.set(red, root, false);
    }

    private void unlink(int z) {
        int[] kids = this.kids;
        int[] parents = this.parents;
        long[] red = this.red;
        int zl = kids[z << 1];
        int zr = kids[(z << 1) | 1];
        boolean removedRed = Bits.get(red, z);
        int x;
        if (zl == 0) {
            x = zr;
            transplant(z, zr);
        } else if (zr == 0) {
            x = zl;
            transplant(z, zl);
        } else {
            int y = successor(z);
            removedRed = Bits.get(red, y);
            x = kids[(y << 1) | 1];
            if (parents[y] == z) {
                parents[x] = y;
            } else {
                transplant(y, x);
                kids[(y << 1) | 1] = zr;
                parents[zr] = y;
            }
            transplant(z, y);
            kids[y << 1] = zl;
            parents[zl] = y;
            Bits.set(red, y, Bits.get(red, z));
        }
        TreeLinks.remove(links, z);
        if (!removedRed) {
            fixAfterErase(x);
        }
        kids[z << 1] = free;
        free = z;
        keys[z] = null;
        size--;
    }

    private void transplant(int u, int v) {
        int p = parents[u];
        if (p == 0) {
            root = v;
        } else {
            kids[(p << 1) | (kids[p << 1] == u ? 0 : 1)] = v;
        }
        parents[v] = p;
    }

    private void fixAfterErase(int x) {
        int[] kids = this.kids;
        int[] parents = this.parents;
        long[] red = this.red;
        while (x != root && !Bits.get(red, x)) {
            int p = parents[x];
            if (x == kids[p << 1]) {
                int w = kids[(p << 1) | 1];
                if (Bits.get(red, w)) {
                    Bits.set(red, w, false);
                    Bits.set(red, p, true);
                    rotateLeft(p);
                    w = kids[(p << 1) | 1];
                }
                if (!Bits.get(red, kids[w << 1]) && !Bits.get(red, kids[(w << 1) | 1])) {
                    Bits.set(red, w, true);
                    x = p;
                } else {
                    if (!Bits.get(red, kids[(w << 1) | 1])) {
                        Bits.set(red, kids[w << 1], false);
                        Bits.set(red, w, true);
                        rotateRight(w);
                        w = kids[(p << 1) | 1];
                    }
                    Bits.set(red, w, Bits.get(red, p));
                    Bits.set(red, p, false);
                    Bits.set(red, kids[(w << 1) | 1], false);
                    rotateLeft(p);
                    x = root;
                }
            } else {
                int w = kids[p << 1];
                if (Bits.get(red, w)) {
                    Bits.set(red, w, false);
                    Bits.set(red, p, true);
                    rotateRight(p);
                    w = kids[p << 1];
                }
                if (!Bits.get(red, kids[(w << 1) | 1]) && !Bits.get(red, kids[w << 1])) {
                    Bits.set(red, w, true);
                    x = p;
                } else {
                    if (!Bits.get(red, kids[w << 1])) {
                        Bits.set(red, kids[(w << 1) | 1], false);
                        Bits.set(red, w, true);
                        rotateLeft(w);
                        w = kids[p << 1];
                    }
                    Bits.set(red, w, Bits.get(red, p));
                    Bits.set(red, p, false);
                    Bits.set(red, kids[w << 1], false);
                    rotateRight(p);
                    x = root;
                }
            }
        }
        Bits.set(red, x, false);
    }

    private void rotateLeft(int x) {
        int[] kids = this.kids;
        int[] parents = this.parents;
        int y = kids[(x << 1) | 1];
        int yl = kids[y << 1];
        kids[(x << 1) | 1] = yl;
        if (yl != 0) {
            parents[yl] = x;
        }
        int p = parents[x];
        parents[y] = p;
        if (p == 0) {
            root = y;
        } else {
            kids[(p << 1) | (kids[p << 1] == x ? 0 : 1)] = y;
        }
        kids[y << 1] = x;
        parents[x] = y;
    }

    private void rotateRight(int x) {
        int[] kids = this.kids;
        int[] parents = this.parents;
        int y = kids[x << 1];
        int yr = kids[(y << 1) | 1];
        kids[x << 1] = yr;
        if (yr != 0) {
            parents[yr] = x;
        }
        int p = parents[x];
        parents[y] = p;
        if (p == 0) {
            root = y;
        } else {
            kids[(p << 1) | (kids[p << 1] == x ? 0 : 1)] = y;
        }
        kids[(y << 1) | 1] = x;
        parents[x] = y;
    }

}
