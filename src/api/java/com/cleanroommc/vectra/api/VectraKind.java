/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api;

/**
 * The sort of structure that a {@link Vectra} is. Ordered and sorted structures report {@link #SET} or {@link #MAP},
 * and {@link VectraMetadata#jdkEquivalent()} tells them apart. A {@link #SEQUENCE} is double-ended.
 */
public enum VectraKind {

    COLLECTION,
    LIST,
    SET,
    SEQUENCE,
    PRIORITY_QUEUE,
    MAP,
    BIMAP,
    MULTIMAP,
    TABLE

}
