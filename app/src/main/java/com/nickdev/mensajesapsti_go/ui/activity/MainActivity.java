package com.nickdev.mensajesapsti_go.ui.activity;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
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

import java.util.List;


public class MainActivity extends AppCompatActivity implements AdapterMensaje.OnMessageClickListener {

    private ActivityMainBinding binding;
    private MainViewModel viewModel; // ViewModel
    private AdapterMensaje messageAdapter;
    private Estudiante currentEstudiante; // Simulación del estudiante logueado


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        currentEstudiante = new Estudiante(1, "Nick", "Steven", "nick_owo@gmail.com", null);

        setupRecyclerView();
        setupListeners();
        setupObservers();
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
// --- NUEVO: Listener para el Filtro General ---
        // - "en la esquina superior izquierda del main activity se observa un icono de filtro que al ser precionado mostrara el dialogo de filtro"
        binding.imgMenu.setOnClickListener(v -> {
            DialogoFiltroMensaje dialogoFiltro = new DialogoFiltroMensaje();
            dialogoFiltro.show(getSupportFragmentManager(), "DialogoFiltroMensaje");
        });



        // Filtro de Fecha (Calendario)
        binding.imgMenu.setOnClickListener(v -> {
            // - "precionarlo me permitirá seleccionar una fecha para después filtrar"
            Toast.makeText(this, "Selector de fecha (próximamente)", Toast.LENGTH_SHORT).show();
            // (Lógica del DatePickerDialog iría aquí)
        });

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

            // Lógica de fecha predeterminada
            // "de forma predeterminada la fecha será de un mes atrás al actual"
            // (Simulamos la fecha del último mensaje)
            if (!messages.isEmpty()) {
                binding.tvFecha.setText(messages.get(0).getFechaHora().split(" ")[0]);
            }
        });

        // Observar el estado del modo selección
        viewModel.getIsSelectionMode().observe(this, isSelected -> {
            messageAdapter.setSelectionMode(isSelected);
            if (isSelected) {
                // - "solo aparecerá cuando se mantenga precionado"
                binding.linearLayout.findViewById(R.id.imgbMasOpciones).setVisibility(View.VISIBLE);
            } else {
                binding.linearLayout.findViewById(R.id.imgbMasOpciones).setVisibility(View.GONE);
            }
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

}