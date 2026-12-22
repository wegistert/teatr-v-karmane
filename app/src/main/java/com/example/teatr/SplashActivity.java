package com.example.teatr;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        SupabaseClient client = SupabaseClient.getInstance(this);
        if (BuildConfig.DEMO) {
            client.setSession("demo", "guest");
            getSharedPreferences("app_prefs", MODE_PRIVATE).edit()
                    .putString("user_id", "guest").putString("user_email", "guest@example.invalid").apply();
        }
        if (client.isAuthenticated()) {
            // Уже авторизован — сразу переходим в главный экран
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
        } else {
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
        }
        finish();
    }
}
