package com.nickdev.mensajesapsti_go.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.nickdev.mensajesapsti.R; // Asegúrate que sea tu R correcto
import com.nickdev.mensajesapsti_go.ui.viewmodel.LoginViewModel;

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

        // Vincular vistas (ids basados en tu layout activity_login.xml)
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
                // Navegar a MainActivity
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                // Limpiar backstack para que no pueda volver al login con "atrás"
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });

        // Observer de Error
        viewModel.getLoginError().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });
    }
}