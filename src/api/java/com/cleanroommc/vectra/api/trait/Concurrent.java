/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.trait;

/**
 * A structure that threads can read and write at the same time without external locking. Each operation on a single
 * key, element or cell is atomic.
 *
 * <p>What an operation over many of them guarantees, such as {@code size} or a traversal, depends on the
 * implementation, and its class documentation states it. A sequence of calls is not atomic as a whole. Views, such as
 * {@code reversed()}, do not carry this marker.
 */
public interface Concurrent { }
