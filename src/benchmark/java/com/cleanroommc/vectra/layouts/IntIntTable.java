/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.layouts;

interface IntIntTable {

    int get(int key);

    int put(int key, int value);

    int remove(int key);

}
