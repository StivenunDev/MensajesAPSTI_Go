package com.nickdev.mensajesapsti_go.ui.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.nickdev.mensajesapsti.R;
import com.nickdev.mensajesapsti_go.data.model.Estudiante;
import com.nickdev.mensajesapsti_go.data.model.Mensaje;
import com.nickdev.mensajesapsti_go.ui.adapter.AdapterMensaje;
import com.nickdev.mensajesapsti_go.ui.dialog.DialogoDetalleMensaje;
import com.nickdev.mensajesapsti_go.ui.dialog.DialogoFiltroMensaje;
import com.nickdev.mensajesapsti_go.ui.dialog.DialogoPerfilUser;
import com.nickdev.mensajesapsti.databinding.ActivityMainBinding;
import com.nickdev.mensajesapsti_go.ui.viewmodel.MainViewModel;
import com.nickdev.mensajesapsti_go.util.SessionManager;

import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import java.util.List;


public class MainActivity extends AppCompatActivity implements AdapterMensaje.OnMessageClickListener {

    private ActivityMainBinding binding;
    private MainViewModel viewModel; // ViewModel
    private AdapterMensaje messageAdapter;
    private Estudiante currentEstudiante; // Simulación del estudiante logueado

    private SessionManager sessionManager;
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    Log.d("DEBUG_NOTIF", "Permiso concedido por el usuario.");
                } else {
                    Log.d("DEBUG_NOTIF", "Permiso denegado por el usuario.");
                    Toast.makeText(this, "Sin permiso, no recibirás avisos de mensajes", Toast.LENGTH_LONG).show();
                }
            });


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        sessionManager = new SessionManager(this);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        currentEstudiante = sessionManager.getEstudiante();

        if (currentEstudiante == null) {

            Intent intent = new Intent(this, LoginActivity.class);

            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        setupRecyclerView();
        setupListeners();
        setupObservers();

        viewModel.registerDeviceFCM();
    }

    private void setupRecyclerView() {
        // El adaptador ahora se inicializa vacío y se actualiza por el LiveData
        messageAdapter = new AdapterMensaje(List.of(), this);
        binding.rbMensajes.setLayoutManager(new LinearLayoutManager(this));
        binding.rbMensajes.setAdapter(messageAdapter);
    }
    private void setupSampleData() {
        // ... (Datos de prueba de mensajes)
        // Simulación de los datos del estudiante logueado (necesario para el diálogo de perfil)
        currentEstudiante = new Estudiante(
                1,
                "Nick",
                "Steven",
                "nick_owo@gmail.com",
                null
        );
    }

    private void setupListeners() {
        // Perfil de Usuario
        binding.imgImagenPerfil.setOnClickListener(v -> {
            DialogoPerfilUser dialogoPerfil = DialogoPerfilUser.newInstance(currentEstudiante);
            dialogoPerfil.show(getSupportFragmentManager(), "DialogoPerfilUser");
        });
        // Filtro General ---
        binding.imgMenu.setOnClickListener(v -> {
            DialogoFiltroMensaje dialogoFiltro = new DialogoFiltroMensaje();
            dialogoFiltro.show(getSupportFragmentManager(), "DialogoFiltroMensaje");
        });

        binding.swipeRefresh.setOnRefreshListener(() -> {
            // Al deslizar, pedimos al ViewModel que cargue de nuevo
            viewModel.loadMessages();
        });

        // Filtro de Fecha (Calendario)


        // Opciones (Copiar/Compartir)
        binding.imgbMasOpciones.setOnClickListener(v -> {
            // - "aparecerá un ventana flotante que dira copiar o compartir"
            List<Mensaje> selected = messageAdapter.getSelectedMessages();
            Toast.makeText(this, "Compartir/Copiar " + selected.size() + " mensajes.", Toast.LENGTH_SHORT).show();

            // (Construir el texto a compartir y los links de descarga aquí)

            viewModel.disableSelectionMode(); // Salir del modo selección
        });

        // Barra de Búsqueda
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Llama al ViewModel para filtrar
                viewModel.filterMessages(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupObservers() {
        // Observar la lista de mensajes
        viewModel.getMessages().observe(this, messages -> {
            messageAdapter.updateList(messages);

            binding.swipeRefresh.setRefreshing(false);

            // Lógica de fecha predeterminada
            if (!messages.isEmpty()) {
                Mensaje ultimoMensaje = messages.get(0);

                // --- CORRECCIÓN DE SEGURIDAD ---
                if (ultimoMensaje.getFechaHora() != null) {
                    // Verificamos si es formato ISO (con T) o normal (con espacio)
                    String fechaRaw = ultimoMensaje.getFechaHora();
                    String fechaSolo = fechaRaw;

                    if (fechaRaw.contains("T")) {
                        fechaSolo = fechaRaw.split("T")[0]; // Formato Backend: 2025-11-30T...
                    } else if (fechaRaw.contains(" ")) {
                        fechaSolo = fechaRaw.split(" ")[0]; // Formato SQL: 2025-11-30 11:57...
                    }

                    binding.tvFecha.setText(fechaSolo);
                } else {
                    binding.tvFecha.setText("Sin fecha");
                }
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            // Sincronizar estado de carga con la ruedita
            // Solo activar la ruedita si NO estamos refrescando manualmente (para evitar conflictos visuales)
            if (!binding.swipeRefresh.isRefreshing()) {
                binding.swipeRefresh.setRefreshing(isLoading);
            }
        });

        // Observar el estado del modo selección
        viewModel.getIsSelectionMode().observe(this, isSelected -> {
            messageAdapter.setSelectionMode(isSelected);
            // Asegúrate de que R.id.imgbMasOpciones existe dentro del layout incluido o directo
            // Si da error, usa binding.imgbMasOpciones directamente si es accesible
            binding.imgbMasOpciones.setVisibility(isSelected ? View.VISIBLE : View.GONE);
        });
    }

    // --- Implementación de OnMessageClickListener ---

    @Override
    public void onMessageClick(Mensaje mensaje) {
        // - "al presionar un blocke de mensaje aparecerá un dialogo de detalle"
        DialogoDetalleMensaje dialogoDetalle = DialogoDetalleMensaje.newInstance(mensaje);
        dialogoDetalle.show(getSupportFragmentManager(), "DialogoDetalleMensaje");
    }

    @Override
    public void onMessageLongClick(Mensaje message) {
        // - "aparecerá... al igual que los checkbox"
        viewModel.enableSelectionMode();
        // Seleccionamos el primer item que inició el long press
        message.setSelected(true);
        messageAdapter.notifyDataSetChanged();
    }

    private void preguntarPermisoNotificacion() {
        // 1. Verificamos versión
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Estamos en Android 13+
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED) {

                Log.d("DEBUG_NOTIF", "Pidiendo permiso al usuario..."); // <--- Mira si sale esto
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            } else {
                Log.d("DEBUG_NOTIF", "El permiso YA estaba concedido."); // <--- O esto
            }
        } else {
            // Estamos en Android 12 o inferior
            Log.d("DEBUG_NOTIF", "No es necesario pedir permiso en esta versión de Android."); // <--- O esto
        }
    }

}