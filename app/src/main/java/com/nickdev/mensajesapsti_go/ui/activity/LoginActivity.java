package com.nickdev.mensajesapsti_go.ui.activity;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.nickdev.mensajesapsti.R;
import com.nickdev.mensajesapsti_go.data.model.api.RegistrarDispositivoRequest;
import com.nickdev.mensajesapsti_go.data.network.ApiClient;
import com.nickdev.mensajesapsti_go.data.network.ApiService;
import com.nickdev.mensajesapsti_go.ui.viewmodel.LoginViewModel;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private LoginViewModel viewModel;
    private EditText etEmail, etPassword;
    private Button btnLogin;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        viewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        // Vincular vistas
        etEmail = findViewById(R.id.txtEmail);
        etPassword = findViewById(R.id.txtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        progressBar = findViewById(R.id.loadingProgressBar);

        setupListeners();
        setupObservers();
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            viewModel.login(email, pass);
        });
    }

    private void setupObservers() {
        // Observer de Carga
        viewModel.getIsLoading().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            btnLogin.setEnabled(!isLoading); // Deshabilitar botón mientras carga
        });

        // Observer de Éxito
        viewModel.getLoginSuccess().observe(this, success -> {
            if (success) {
                Toast.makeText(this, "¡Bienvenido!", Toast.LENGTH_SHORT).show();
                // Iniciamos el proceso de registro del dispositivo antes de cambiar de pantalla
                registrarDispositivoEnBackend();
            }
        });

        // Observer de Error
        viewModel.getLoginError().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Obtiene el token de Firebase, recopila metadatos y los envía al servidor.
     */
    private void registrarDispositivoEnBackend() {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (!task.isSuccessful()) {
                // Si falla Firebase, dejamos pasar al usuario igual (pero sin notificaciones)
                irAMainActivity();
                return;
            }

            // 1. Obtener el token nuevo
            String tokenFirebase = task.getResult();

            // 2. Obtener metadatos del hardware
            Map<String, String> metadata = obtenerMetadatosDispositivo();

            // 3. Crear el request (token + metadatos)
            RegistrarDispositivoRequest deviceReq = new RegistrarDispositivoRequest(tokenFirebase, metadata);

            // 4. Enviar al backend usando el cliente privado (que incluye el token de sesión)
            ApiService apiPrivate = ApiClient.getPrivateClient(this);

            apiPrivate.registrarDispositivo(deviceReq).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    // Éxito o error del servidor (400, 500), igual pasamos a la app
                    irAMainActivity();
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    // Fallo de red, igual pasamos a la app
                    irAMainActivity();
                }
            });
        });
    }

    /**
     * Navegación a la pantalla principal
     */
    private void irAMainActivity() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        // Limpiar backstack para que no pueda volver al login con "atrás"
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * Recopila información del dispositivo para la base de datos
     */
    private Map<String, String> obtenerMetadatosDispositivo() {
        Map<String, String> metadata = new HashMap<>();

        metadata.put("marca", Build.MANUFACTURER);       // Ej: Xiaomi
        metadata.put("modelo", Build.MODEL);             // Ej: Redmi Note 8
        metadata.put("android_version", Build.VERSION.RELEASE); // Ej: 11
        metadata.put("device", Build.DEVICE);            // Ej: ginkgo
        metadata.put("app_version", "1.0");              // Versión de tu app

        return metadata;
    }
}