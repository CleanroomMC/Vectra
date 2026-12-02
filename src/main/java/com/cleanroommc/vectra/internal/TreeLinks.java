/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

/**
 * Node zero joins the last and first nodes. Rotations preserve this order.
 */
public final class TreeLinks {

    private TreeLinks() { }

    public static void insert(int[] links, int slot, int node) {
        int parent = slot >>> 1;
        int previous = (slot & 1) == 0 ? links[slot] : parent;
        int next = (slot & 1) == 0 ? parent : links[slot];
        links[node << 1] = previous;
        links[(node << 1) | 1] = next;
        links[(previous << 1) | 1] = node;
        links[next << 1] = node;
    }

    public static void remove(int[] links, int node) {
        int previous = links[node << 1];
        int next = links[(node << 1) | 1];
        links[(previous << 1) | 1] = next;
        links[next << 1] = previous;
    }

}
