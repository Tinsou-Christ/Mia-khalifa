package com.corex.vps.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.corex.vps.R;
import com.corex.vps.security.BiometricHelper;

public class LockActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lock);

        BiometricHelper.authenticate(this, new BiometricHelper.Callback() {
            @Override
            public void onSuccess() {
                startActivity(new Intent(LockActivity.this, MainActivity.class));
                finish();
            }

            @Override
            public void onError(String msg) {
                Toast.makeText(LockActivity.this, "Auth failed: " + msg, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
