package com.corex.vps.security;

import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;
import java.util.concurrent.Executor;

public class BiometricHelper {
    public interface Callback { void onSuccess(); void onError(String msg); }

    public static void authenticate(FragmentActivity activity, Callback cb) {
        Executor exec = ContextCompat.getMainExecutor(activity);
        BiometricPrompt prompt = new BiometricPrompt(activity, exec,
            new BiometricPrompt.AuthenticationCallback() {
                @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult r) { cb.onSuccess(); }
                @Override public void onAuthenticationError(int code, CharSequence err) { cb.onError(err.toString()); }
            });
        BiometricPrompt.PromptInfo info = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("COREX Unlock")
                .setSubtitle("Authenticate to manage your VPS")
                .setNegativeButtonText("Use PIN")
                .build();
        prompt.authenticate(info);
    }
}