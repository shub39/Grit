/*
 * Copyright (C) 2026  Shubham Gorai
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.shub39.grit.shared.ui

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Suspending biometric authenticator supplied by the platform host.
 *
 * Returns `true` when the user is authenticated, and also when the platform has no biometrics to
 * offer. Hosts without biometric support (desktop, previews) can rely on the default and never
 * provide a value.
 */
val LocalBiometricAuth: ProvidableCompositionLocal<suspend () -> Boolean> =
    staticCompositionLocalOf {
        { true }
    }
