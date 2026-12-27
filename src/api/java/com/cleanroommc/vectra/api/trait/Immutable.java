/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.trait;

/**
 * A structure whose contents never change. Methods that would change it throw {@link UnsupportedOperationException}.
 * Views of such a structure, such as {@code reversed()}, may not carry this marker.
 */
public interface Immutable { }
