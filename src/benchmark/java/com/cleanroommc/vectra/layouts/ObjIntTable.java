/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.layouts;

interface ObjIntTable<K> {

    int get(K key);

    int put(K key, int value);

    int remove(K key);

}
