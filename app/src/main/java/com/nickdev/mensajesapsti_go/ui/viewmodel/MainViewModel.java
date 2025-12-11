package com.nickdev.mensajesapsti_go.ui.viewmodel;

import android.app.Application;
import android.os.Build;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.messaging.FirebaseMessaging;
import com.nickdev.mensajesapsti_go.data.model.Mensaje;
import com.nickdev.mensajesapsti_go.data.model.api.RegistrarDispositivoRequest;
import com.nickdev.mensajesapsti_go.data.network.ApiClient;
import com.nickdev.mensajesapsti_go.data.network.ApiService;
import com.nickdev.mensajesapsti_go.util.SessionManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainViewModel extends AndroidViewModel {

    // Variables de datos
    private final MutableLiveData<List<Mensaje>> messagesList = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    // --- NUEVO: Variable para el estado de selección ---
    private final MutableLiveData<Boolean> isSelectionMode = new MutableLiveData<>(false);

    private ApiService apiService;
    private SessionManager sessionManager;

    // Listas auxiliares para la búsqueda local
    private List<Mensaje> allMessagesCache = new ArrayList<>();

    public MainViewModel(@NonNull Application application) {
        super(application);
        apiService = ApiClient.getPublicClient();
        sessionManager = new SessionManager(application);

        loadMessages(); // Cargar automáticamente al iniciar
    }

    // --- Getters para observar desde el Activity ---
    public LiveData<List<Mensaje>> getMessages() { return messagesList; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }

    // --- NUEVO: Getter para el modo selección ---
    public LiveData<Boolean> getIsSelectionMode() { return isSelectionMode; }

    // --- Lógica de Carga de Mensajes ---
    public void loadMessages() {
        int userId = sessionManager.getUserId();

        if (userId == -1) {
            // Manejar caso de no logueado si es necesario
            return;
        }

        isLoading.setValue(true);

        // LLAMADA REAL AL BACKEND
        apiService.getMensajesEstudiante(userId).enqueue(new Callback<List<Mensaje>>() {
            @Override
            public void onResponse(Call<List<Mensaje>> call, Response<List<Mensaje>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    allMessagesCache = response.body(); // Guardamos copia para el buscador
                    messagesList.setValue(allMessagesCache);
                } else {
                    Toast.makeText(getApplication(), "Error al obtener mensajes", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Mensaje>> call, Throwable t) {
                isLoading.setValue(false);
                Toast.makeText(getApplication(), "Sin conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- Lógica de Filtrado Local (Buscador) ---
    public void filterMessages(String query) {
        if (query.isEmpty()) {
            messagesList.setValue(allMessagesCache);
            return;
        }

        List<Mensaje> filtered = new ArrayList<>();
        String q = query.toLowerCase();

        for (Mensaje m : allMessagesCache) {
            // Nota: Asegúrate de que tu modelo Mensaje tenga getCuerpo() o getContenido() según corresponda
            if (m.getTitulo().toLowerCase().contains(q) ||
                    (m.getContenido() != null && m.getContenido().toLowerCase().contains(q))) {
                filtered.add(m);
            }
        }
        messagesList.setValue(filtered);
    }

    // --- NUEVO: Métodos para controlar el Modo Selección ---

    public void enableSelectionMode() {
        isSelectionMode.setValue(true);
    }

    public void disableSelectionMode() {
        isSelectionMode.setValue(false);
    }

    /**
     * Obtiene el token FCM y registra el dispositivo en el Backend con sus metadatos.
     */
    public void registerDeviceFCM() {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        return; // Falló la obtención del token
                    }

                    // 1. Obtener el Token
                    String token = task.getResult();

                    // 2. Recopilar Metadatos del Dispositivo (Para diferenciarlo en la BD)
                    Map<String, String> metadata = new HashMap<>();
                    metadata.put("marca", Build.MANUFACTURER);      // Ej: Samsung
                    metadata.put("modelo", Build.MODEL);            // Ej: SM-A515F
                    metadata.put("android_version", Build.VERSION.RELEASE); // Ej: 12
                    metadata.put("sdk_int", String.valueOf(Build.VERSION.SDK_INT)); // Ej: 31

                    // 3. Crear el Request
                    RegistrarDispositivoRequest request = new RegistrarDispositivoRequest(token, metadata);

                    // 4. Enviar al Backend
                    apiService.registrarDispositivo(request).enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            if (response.isSuccessful()) {
                                // ¡Éxito! Dispositivo registrado.
                                // Ahora el backend sabe que este usuario usa un Samsung con Android 12.
                            }
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            // Manejar error silenciosamente o reintentar
                        }
                    });
                });
    }
}