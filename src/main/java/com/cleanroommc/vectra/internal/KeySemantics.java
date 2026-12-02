/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

public interface KeySemantics {

    Object keySemantics();

    interface Identity extends KeySemantics {

        @Override
        default Object keySemantics() {
            return Identity.class;
        }

    }

}
