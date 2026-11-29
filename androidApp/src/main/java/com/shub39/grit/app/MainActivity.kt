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
package com.shub39.grit.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.ComposeRuntimeFlags
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ExperimentalComposeApi
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shub39.grit.billing.PaywallPage
import com.shub39.grit.core.interfaces.BiometricUtils
import com.shub39.grit.shared.ui.LocalBiometricAuth
import com.shub39.grit.shared.ui.components.InitialLoading
import com.shub39.grit.shared.ui.navigation.GritNavDisplay
import com.shub39.grit.shared.ui.theme.GritTheme
import com.shub39.grit.shared.ui.viewmodel.MainViewModel
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.init
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : FragmentActivity() {
    private val mainViewModel: MainViewModel by viewModel()

    @OptIn(ExperimentalComposeApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen()
        enableEdgeToEdge()

        ComposeRuntimeFlags.isLinkBufferComposerEnabled = true

        FileKit.init(this)

        setContent {
            val state by mainViewModel.state.collectAsStateWithLifecycle()

            var showContent by remember { mutableStateOf(false) }

            LaunchedEffect(state.isAppUnlocked, state.isBiometricLockOn) {
                state.isBiometricLockOn?.let {
                    when {
                        !it || state.isAppUnlocked -> showContent = true
                        else -> {
                            showBiometricPrompt(
                                onSuccess = {
                                    mainViewModel.setAppUnlocked(true)
                                    showContent = true
                                },
                                onError = { errorCode, errString ->
                                    handleBiometricError(errorCode, errString) {
                                        showContent = true
                                    }
                                },
                            )
                        }
                    }
                }
            }

            val biometricAuthenticator: suspend () -> Boolean = remember { ::authenticateBiometric }

            CompositionLocalProvider(LocalBiometricAuth provides biometricAuthenticator) {
                if (showContent) {
                    GritNavDisplay { isPlusUser, onDismissRequest ->
                        PaywallPage(isPlusUser = isPlusUser, onDismissRequest = onDismissRequest)
                    }
                } else {
                    GritTheme(theme = state.theme) { InitialLoading() }
                }
            }
        }
    }

    private fun showBiometricPrompt(onSuccess: () -> Unit, onError: (Int, CharSequence) -> Unit) {
        val executor = ContextCompat.getMainExecutor(this)
        val biometricPrompt =
            BiometricPrompt(
                this,
                executor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(
                        result: BiometricPrompt.AuthenticationResult
                    ) {
                        super.onAuthenticationSucceeded(result)
                        onSuccess()
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        super.onAuthenticationError(errorCode, errString)
                        onError(errorCode, errString)
                    }
                },
            )

        val biometricUtils by inject<BiometricUtils>()
        val promptInfo =
            BiometricPrompt.PromptInfo.Builder()
                .setTitle("Biometric Lock")
                .setAllowedAuthenticators(biometricUtils.getAuthenticators())
                .build()

        biometricPrompt.authenticate(promptInfo)
    }

    /** Bridges the callback based [showBiometricPrompt] into a suspending call for the UI layer. */
    private suspend fun authenticateBiometric(): Boolean =
        suspendCancellableCoroutine { continuation ->
            showBiometricPrompt(
                onSuccess = { continuation.resume(true) },
                onError = { errorCode, _ ->
                    if (errorCode.isUserCancellation()) {
                        Toast.makeText(
                                this,
                                "Biometric authentication required",
                                Toast.LENGTH_SHORT,
                            )
                            .show()
                    }
                    continuation.resume(
                        errorCode == BiometricPrompt.ERROR_NO_BIOMETRICS ||
                            errorCode == BiometricPrompt.ERROR_HW_NOT_PRESENT ||
                            errorCode == BiometricPrompt.ERROR_HW_UNAVAILABLE
                    )
                },
            )
        }

    private fun Int.isUserCancellation(): Boolean =
        this == BiometricPrompt.ERROR_USER_CANCELED ||
            this == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
            this == BiometricPrompt.ERROR_CANCELED

    private fun handleBiometricError(
        errorCode: Int,
        errString: CharSequence,
        onComplete: () -> Unit,
    ) {
        when (errorCode) {
            BiometricPrompt.ERROR_USER_CANCELED,
            BiometricPrompt.ERROR_NEGATIVE_BUTTON,
            BiometricPrompt.ERROR_CANCELED -> {
                Toast.makeText(this, "Biometric Authentication Failed", Toast.LENGTH_SHORT).show()
                finish()
            }

            BiometricPrompt.ERROR_NO_BIOMETRICS,
            BiometricPrompt.ERROR_HW_NOT_PRESENT,
            BiometricPrompt.ERROR_HW_UNAVAILABLE -> {
                mainViewModel.setAppUnlocked(true)
                mainViewModel.setBiometricLock(false)

                Toast.makeText(this, "Biometric Authentication Failed", Toast.LENGTH_LONG).show()
                onComplete()
            }

            else -> {
                Toast.makeText(this, "Authentication error: $errString", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
