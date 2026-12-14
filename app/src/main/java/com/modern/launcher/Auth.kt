package com.modern.launcher

import android.widget.Toast
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/**
 * Asks for fingerprint / face / device PIN. [onSuccess] runs only after a successful check.
 * If the phone has no screen lock at all, nothing opens (fail closed).
 */
fun authenticate(activity: FragmentActivity, title: String, onSuccess: () -> Unit) {
    val allowed = BIOMETRIC_WEAK or DEVICE_CREDENTIAL
    if (BiometricManager.from(activity).canAuthenticate(allowed) != BiometricManager.BIOMETRIC_SUCCESS) {
        Toast.makeText(
            activity,
            "فعّل قفل الشاشة أو البصمة من إعدادات الجهاز أولًا",
            Toast.LENGTH_LONG
        ).show()
        return
    }
    val prompt = BiometricPrompt(
        activity,
        ContextCompat.getMainExecutor(activity),
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess()
            }
        }
    )
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle(title)
        .setAllowedAuthenticators(allowed)
        .build()
    prompt.authenticate(info)
}
