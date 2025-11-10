package com.nickdev.mensajesapsti_go.ui.activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.nickdev.mensajesapsti.R;
import com.nickdev.mensajesapsti.databinding.ActivityCuentaBinding; // Importar ViewBinding
import com.nickdev.mensajesapsti_go.ui.dialog.DialogoCambioContrasenia;
import com.nickdev.mensajesapsti_go.ui.viewmodel.CuentaViewModel;
public class Cuenta extends AppCompatActivity {

    private ActivityCuentaBinding binding;
    private CuentaViewModel viewModel;


    // Launcher para el selector de imágenes de la galería
    private final ActivityResultLauncher<Intent> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                    Uri imageUri = result.getData().getData();
                    viewModel.setNewProfileImageUri(imageUri);
                }
            });
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityCuentaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(CuentaViewModel.class);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_cuenta), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupListeners();
        setupObservers();
    }

    private void setupListeners() {
        // - "permitirá seleccionar una imagen de la galería del celular"
        binding.llyCambiarFotoPerfil.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            pickImageLauncher.launch(intent);
        });

        // - "al ser precionado el tv de cambiar contraseña se abrirá el fragmento"
        binding.rvCambiarContrasenia.setOnClickListener(v -> {
            DialogoCambioContrasenia dialog = new DialogoCambioContrasenia();
            dialog.show(getSupportFragmentManager(), "DialogoCambioContrasenia");
        });

        // Botón de atrás en la Toolbar
        binding.tobCuenta.setNavigationOnClickListener(v -> finish());
    }

    private void setupObservers() {
        // Observar la URI de la imagen de perfil
        viewModel.getProfileImageUri().observe(this, uri -> {
            binding.imgImagenPerfilDPU.setImageURI(uri);
            Toast.makeText(this, "Foto de perfil actualizada (simulación).", Toast.LENGTH_SHORT).show();
        });

        // Observar el resultado del cambio de contraseña
        viewModel.getPasswordChangeResult().observe(this, result -> {
            Toast.makeText(this, result, Toast.LENGTH_LONG).show();
        });
    }
}