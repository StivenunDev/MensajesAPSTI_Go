package com.nickdev.mensajesapsti_go.ui.activity;

import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.nickdev.mensajesapsti.databinding.ActivityNotificacionBinding; // ViewBinding
import com.nickdev.mensajesapsti_go.ui.viewmodel.NotificacionViewModel;
import com.nickdev.mensajesapsti.R;
public class Notificacion extends AppCompatActivity {

    private ActivityNotificacionBinding binding;
    private NotificacionViewModel viewModel;

    // Launcher para el Selector de Tono
    private final ActivityResultLauncher<Intent> ringtonePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri.class);
                    String name = "Silencio";
                    if (uri != null) {
                        android.media.Ringtone r = RingtoneManager.getRingtone(this, uri);
                        name = r.getTitle(this);
                    }
                    viewModel.setRingtone(name, uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityNotificacionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(NotificacionViewModel.class);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_notification), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        setupListeners();
        setupObservers();
    }

    private void setupListeners() {
        // - "permetira reproducir sonido por los mensajes entrantes o no"
        binding.swTonoMensaje.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (buttonView.isPressed()) { // Solo actualizar si el usuario lo presionó
                viewModel.setSoundEnabled(isChecked);
            }
        });

        // - "permitirá seleccionar un tono de mensaje según lo que tenga el sistema"
        binding.tvTonoNotificacion.setOnClickListener(v -> {
            Intent intent = new Intent(RingtoneManager.ACTION_RINGTONE_PICKER);
            intent.putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION);
            ringtonePickerLauncher.launch(intent);
        });

        // - "mostrará según el celular los diferentes modos de vibración"
        binding.llyVibracin.setOnClickListener(v -> {
            // Abre la configuración de sonido del sistema
            try {
                Intent intent = new Intent(Settings.ACTION_SOUND_SETTINGS);
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "No se pudo abrir la configuración.", Toast.LENGTH_SHORT).show();
            }
        });

        // Botón de atrás en la Toolbar
        binding.tobCuenta.setNavigationOnClickListener(v -> finish());
    }

    private void setupObservers() {
        // Observar el estado del sonido
        viewModel.isSoundEnabled().observe(this, isEnabled -> {
            binding.swTonoMensaje.setChecked(isEnabled);
        });

        // Observar el nombre del tono
        viewModel.getRingtoneName().observe(this, name -> {
            // Actualiza el texto (agregamos el nombre debajo del título)
            binding.tvTonoNotificacion.setText("Tono de notificación\n" + name);
        });

        // Observar el modo de vibración
        viewModel.getVibrationMode().observe(this, mode -> {
            binding.tvNombreVibracion.setText(mode);
        });
    }
}