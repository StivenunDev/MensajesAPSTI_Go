package com.nickdev.mensajesapsti_go.ui.activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.nickdev.mensajesapsti_go.util.SessionManager;
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // No necesitas un layout para el Splash, es solo lógica

        SessionManager sessionManager = new SessionManager(this);

        // Espera 1 segundo para mostrar el logo (opcional)
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent;
            if (sessionManager.isLoggedIn()) {
                // Si hay sesión, ir a MainActivity
                intent = new Intent(SplashActivity.this, MainActivity.class);
            } else {
                // Si no hay sesión, ir a LoginActivity
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }
            startActivity(intent);
            finish(); // Cierra la SplashActivity
        }, 1000); // 1 segundo de espera
    }
}
