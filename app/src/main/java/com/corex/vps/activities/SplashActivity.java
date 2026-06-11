package com.corex.vps.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.corex.vps.R;
import com.corex.vps.security.CryptoManager;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            try {
                CryptoManager crypto = new CryptoManager(SplashActivity.this);
                String hasLock = crypto.getString("app_locked", "no");
                if ("yes".equals(hasLock)) {
                    startActivity(new Intent(this, LockActivity.class));
                } else {
                    startActivity(new Intent(this, MainActivity.class));
                }
            } catch (Exception e) {
                startActivity(new Intent(this, MainActivity.class));
            }
            finish();
        }, 1500);
    }
}
