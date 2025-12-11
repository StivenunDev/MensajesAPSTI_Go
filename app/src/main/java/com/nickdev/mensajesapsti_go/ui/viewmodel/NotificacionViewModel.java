package com.nickdev.mensajesapsti_go.ui.viewmodel;

import android.app.Application;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.nickdev.mensajesapsti_go.data.model.Estudiante;
import com.nickdev.mensajesapsti_go.data.model.Mensaje;
import com.nickdev.mensajesapsti_go.data.network.ApiClient;
import com.nickdev.mensajesapsti_go.data.network.ApiService;
import com.nickdev.mensajesapsti_go.util.SessionManager;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NotificacionViewModel extends AndroidViewModel {

    private final MutableLiveData<List<Mensaje>> mensajes = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private final SessionManager sessionManager;

    public NotificacionViewModel(@NonNull Application application) {
        super(application);
        sessionManager = new SessionManager(application);
    }

    public LiveData<List<Mensaje>> getMensajes() { return mensajes; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }

    public void cargarNotificaciones() {
        Estudiante estudiante = sessionManager.getEstudiante();
        if (estudiante == null) return;

        isLoading.setValue(true);
        // Usamos cliente privado porque requiere autenticación
        ApiService api = ApiClient.getPrivateClient(getApplication());

        api.getMensajesEstudiante(estudiante.getId()).enqueue(new Callback<List<Mensaje>>() {
            @Override
            public void onResponse(Call<List<Mensaje>> call, Response<List<Mensaje>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    mensajes.setValue(response.body());
                } else {
                    Toast.makeText(getApplication(), "Error al cargar notificaciones", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Mensaje>> call, Throwable t) {
                isLoading.setValue(false);
                Toast.makeText(getApplication(), "Error de red", Toast.LENGTH_SHORT).show();
            }
        });
    }
}