package com.nickdev.mensajesapsti_go.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.bumptech.glide.Glide;
import com.nickdev.mensajesapsti.R;
import com.nickdev.mensajesapsti.databinding.ActivityCuentaBinding;
import com.nickdev.mensajesapsti_go.ui.viewmodel.CuentaViewModel;

public class Cuenta extends AppCompatActivity {

    private ActivityCuentaBinding binding;
    private CuentaViewModel viewModel;

    // Selector de imágenes
    private final ActivityResultLauncher<String> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    viewModel.updateProfileImage(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCuentaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(CuentaViewModel.class);

        setupListeners();
        setupObservers();
    }

    private void setupListeners() {
        // Cambiar Foto
        binding.llyCambiarFotoPerfil.setOnClickListener(v -> {
            pickImageLauncher.launch("image/*");
        });

        // Cerrar Sesión (Necesitas agregar un botón o usar uno existente en tu XML)
        // Suponiendo que tienes un layout que permita logout, o si usas el del DialogoPerfil:
        // Si no tienes botón de logout en activity_cuenta.xml, puedes agregarlo.

        binding.tobCuenta.setNavigationOnClickListener(v -> finish());
    }

    private void setupObservers() {
        // Mostrar datos del usuario
        viewModel.getEstudianteData().observe(this, estudiante -> {
            if (estudiante != null) {

                // Cargar Imagen
                String url = estudiante.getProfileImageUrl(); // O getFotoUrl()
                if (url != null && !url.startsWith("http")) {
                    url = "http://192.168.1.40:3000/" + url; // Tu IP
                }

                Glide.with(this)
                        .load(url)
                        .placeholder(R.drawable.usuarioreceptor)
                        .error(R.drawable.usuarioreceptor)
                        .fallback(R.drawable.usuarioreceptor)
                        .into(binding.imgImagenPerfilDPU);
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            // Manejar loading (opcional: deshabilitar botones)
        });
    }
}