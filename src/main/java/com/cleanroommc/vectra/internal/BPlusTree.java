/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.function.IntFunction;

/**
 * Each branch key is the maximum key in its child. The extra slot holds an overflow until the split.
 */
public final class BPlusTree<K, V> {

    private final IntFunction<K> keys;
    private final IntFunction<V> values;

    private final int leafCapacity;
    private final int branchCapacity;

    public Page<K, V> first;
    public Page<K, V> last;
    public Page<K, V> root;

    public BPlusTree(IntFunction<K> keys, IntFunction<V> values, int leafCapacity, int branchCapacity) {
        this.keys = keys;
        this.values = values;
        this.leafCapacity = leafCapacity;
        this.branchCapacity = branchCapacity;
        first = last = root = new Page<>(keys, values, true, Math.min(16, leafCapacity));
    }

    public void clear() {
        first = last = root = new Page<>(keys, values, true, Math.min(16, leafCapacity));
    }

    public void inserted(Page<K, V> page, int index) {
        if (++page.count <= page.capacity) {
            if (index == page.count - 1) {
                updateMax(page);
            }
            return;
        }
        // The first leaf starts small. Grow it once before any splits.
        if (page.count <= leafCapacity) {
            Page<K, V> grown = new Page<>(keys, values, true, leafCapacity);
            page.copy(0, grown, 0, page.count);
            grown.count = page.count;
            first = last = root = grown;
            return;
        }
        do {
            Page<K, V> right = new Page<>(keys, values, page.children == null, page.count - 1);
            int middle = page.count >>> 1;
            right.count = page.count - middle;
            page.copy(middle, right, 0, right.count);
            page.truncate(middle);
            if (page.children == null) {
                right.next = page.next;
                right.previous = page;
                if (right.next != null) {
                    right.next.previous = right;
                } else {
                    last = right;
                }
                page.next = right;
            }

            Page<K, V> parent = page.parent;
            if (parent == null) {
                parent = root = new Page<>(keys, values, false, branchCapacity);
                parent.count = 1;
                parent.children[0] = page;
                page.parent = parent;
            }
            int at = page.index + 1;
            parent.copy(at, parent, at + 1, parent.count - at);
            parent.count++;
            parent.children[at] = right;
            right.parent = parent;
            right.index = at;
            page.publishMax();
            right.publishMax();
            page = parent;
        } while (page.count > branchCapacity);
        updateMax(page);
    }

    public void removeAt(Page<K, V> page, int index) {
        page.copy(index + 1, page, index, page.count - index - 1);
        page.truncate(page.count - 1);
        if (page.count >= leafCapacity / 2) {
            if (index == page.count) {
                updateMax(page);
            }
            return;
        }
        while (page.parent != null && page.count < (page.children == null ? leafCapacity : branchCapacity) / 2) {
            Page<K, V> parent = page.parent;
            int at = Math.max(0, page.index - 1);
            Page<K, V> left = parent.children[at];
            Page<K, V> right = parent.children[at + 1];
            int total = left.count + right.count;
            if (total > (page.children == null ? leafCapacity : branchCapacity)) {
                int delta = (total >>> 1) - left.count;
                if (delta > 0) {
                    right.copy(0, left, left.count, delta);
                    right.copy(delta, right, 0, right.count - delta);
                    left.count += delta;
                    right.truncate(right.count - delta);
                } else {
                    right.copy(0, right, -delta, right.count);
                    left.copy(left.count + delta, right, 0, -delta);
                    right.count -= delta;
                    left.truncate(left.count + delta);
                }
                left.publishMax();
                updateMax(right);
                return;
            }
            right.copy(0, left, left.count, right.count);
            left.count = total;
            if (left.children == null) {
                left.next = right.next;
                if (left.next != null) {
                    left.next.previous = left;
                } else {
                    last = left;
                }
            }
            left.publishMax();
            parent.copy(at + 2, parent, at + 1, parent.count - at - 2);
            parent.truncate(parent.count - 1);
            page = parent;
        }
        if (page == root && page.children != null && page.count == 1) {
            root = page.children[0];
            root.parent = null;
        } else {
            updateMax(page);
        }
    }

    private void updateMax(Page<K, V> page) {
        while (page.parent != null) {
            page.publishMax();
            if (page.index != page.parent.count - 1) {
                break;
            }
            page = page.parent;
        }
    }

    public static final class Page<K, V> {

        public final K keys;
        public final V values;
        public final Page<K, V>[] children;
        private final int capacity;

        public Page<K, V> previous;
        public Page<K, V> next;
        public int count;
        private Page<K, V> parent;
        private int index;

        @SuppressWarnings("unchecked")
        private Page(IntFunction<K> keys, IntFunction<V> values, boolean leaf, int capacity) {
            this.capacity = capacity;
            this.keys = keys.apply(capacity + 1);
            this.values = leaf && values != null ? values.apply(capacity + 1) : null;
            children = leaf ? null : (Page<K, V>[]) new Page<?, ?>[capacity + 1];
        }

        public void copy(int from, Page<K, V> target, int to, int length) {
            if (length == 0) {
                return;
            }
            System.arraycopy(keys, from, target.keys, to, length);
            if (values != null) {
                System.arraycopy(values, from, target.values, to, length);
            } else if (children != null) {
                System.arraycopy(children, from, target.children, to, length);
                for (int i = to; i < to + length; i++) {
                    Page<K, V> child = target.children[i];
                    child.parent = target;
                    child.index = i;
                }
            }
        }

        private void publishMax() {
            System.arraycopy(keys, count - 1, parent.keys, index, 1);
        }

        private void truncate(int size) {
            if (keys instanceof Object[] objects) {
                Arrays.fill(objects, size, count, null);
            }
            if (values instanceof Object[] objects) {
                Arrays.fill(objects, size, count, null);
            }
            if (children != null) {
                Arrays.fill(children, size, count, null);
            }
            count = size;
        }

    }

    public abstract static class Traversal<K, V> {

        private final BPlusTree<K, V> tree;
        private final boolean descending;

        protected int slot;
        private Page<K, V> next;
        private int index;
        private Page<K, V> current;

        protected Traversal(BPlusTree<K, V> tree, boolean descending) {
            this.tree = tree;
            this.descending = descending;
            if (tree.first.count != 0) {
                next = descending ? tree.last : tree.first;
                index = descending ? next.count - 1 : 0;
            }
        }

        public final boolean hasNext() {
            return next != null;
        }

        protected final Page<K, V> advance() {
            if (next == null) {
                throw new NoSuchElementException();
            }
            current = next;
            slot = index;
            if (descending) {
                if (--index < 0) {
                    next = next.previous;
                    if (next != null) {
                        index = next.count - 1;
                    }
                }
            } else if (++index == next.count) {
                next = next.next;
                index = 0;
            }
            return current;
        }

        protected final Page<K, V> current() {
            if (current == null) {
                throw new IllegalStateException();
            }
            return current;
        }

        protected final void removeCurrent() {
            Page<K, V> page = current();
            // A right sibling can absorb entries from the left or merge into it.
            Page<K, V> left = page.index == 0 ? null : page.previous;
            int before = left == null ? 0 : left.count;
            tree.removeAt(page, slot);
            current = null;
            if (left != null) {
                if (left.next != page) {
                    page = left;
                    slot += before;
                } else {
                    slot += before - left.count;
                }
            }
            next = page;
            index = slot;
            if (descending) {
                if (--index < 0) {
                    next = page.previous;
                    if (next != null) {
                        index = next.count - 1;
                    }
                }
            } else if (index == page.count) {
                next = page.next;
                index = 0;
            }
        }

    }

}
