package com.nickdev.mensajesapsti_go.ui.activity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.nickdev.mensajesapsti.databinding.ActivityNotificacionBinding;

public class Notificacion extends AppCompatActivity {

    private ActivityNotificacionBinding binding;

    // Nombre para guardar las preferencias de esta pantalla
    private static final String PREFS_NAME = "NotificacionPrefs";
    private static final String KEY_SOUND_ENABLED = "sound_enabled";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNotificacionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupToolbar();
        setupPreferences();
        setupListeners();
    }

    private void setupToolbar() {
        // Configurar el botón de atrás en la Toolbar (id: tobCuenta en tu XML)
        binding.tobCuenta.setNavigationOnClickListener(v -> finish());
    }

    private void setupPreferences() {
        // Cargar el estado guardado del Switch
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean isSoundEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true);

        binding.swTonoMensaje.setChecked(isSoundEnabled);
    }

    private void setupListeners() {
        // 1. Lógica del Switch "Tono de mensaje"
        // Permitir cambiar el switch tocando todo el contenedor (llyTonoMensaje)
        binding.llyTonoMensaje.setOnClickListener(v -> {
            binding.swTonoMensaje.toggle(); // Cambia el estado visual
        });

        // Guardar la preferencia cuando el switch cambie
        binding.swTonoMensaje.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit().putBoolean(KEY_SOUND_ENABLED, isChecked).apply();

            // Opcional: Mostrar feedback
            String estado = isChecked ? "activado" : "desactivado";
            // Toast.makeText(this, "Sonido " + estado, Toast.LENGTH_SHORT).show();
        });


        // 2. Lógica para "Tono de notificación" y "Vibración"
        // En Android 8.0+ (API 26), el sonido y vibración se gestionan en los "Canales de Notificación" del sistema.
        // La mejor práctica es redirigir al usuario a la pantalla de configuración de la App.

        binding.tvTonoNotificacion.setOnClickListener(v -> abrirAjustesDeNotificacion());
        binding.llyVibracin.setOnClickListener(v -> abrirAjustesDeNotificacion());
    }

    private void abrirAjustesDeNotificacion() {
        try {
            Intent intent = new Intent();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // Ir directamente a los ajustes de canal de notificación de la app
                intent.setAction(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
                intent.putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
            } else {
                // Para versiones antiguas, ir a detalles de la app
                intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                intent.setData(android.net.Uri.parse("package:" + getPackageName()));
            }
            startActivity(intent);
            Toast.makeText(this, "Configura el sonido y vibración en los ajustes del sistema", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "No se pudieron abrir los ajustes", Toast.LENGTH_SHORT).show();
        }
    }
}