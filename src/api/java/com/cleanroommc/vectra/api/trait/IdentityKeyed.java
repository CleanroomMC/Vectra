/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.trait;

/**
 * A structure that tells its keys or elements apart with {@code ==} and {@link System#identityHashCode}, so equal
 * instances stay separate. Copying one into a structure that uses {@code equals} can merge keys.
 *
 * <p>Unmodifiable copies of such a structure carry this marker too. JDK views, such as {@code asMap()}, do not.
 */
public interface IdentityKeyed { }
