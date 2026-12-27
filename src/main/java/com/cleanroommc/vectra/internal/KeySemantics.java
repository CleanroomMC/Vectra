/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

import com.cleanroommc.vectra.api.trait.IdentityKeyed;

public interface KeySemantics {

    Object keySemantics();

    interface Identity extends KeySemantics, IdentityKeyed {

        @Override
        default Object keySemantics() {
            return Identity.class;
        }

    }

}
