package com.nickdev.mensajesapsti_go.ui.viewmodel;

import android.app.Application;
import android.content.Context;
import android.net.Uri;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.nickdev.mensajesapsti_go.data.model.Estudiante;
import com.nickdev.mensajesapsti_go.data.model.api.UpdateEstudianteRequest;
import com.nickdev.mensajesapsti_go.data.network.ApiClient;
import com.nickdev.mensajesapsti_go.data.network.ApiService;
import com.nickdev.mensajesapsti_go.util.InputStreamRequestBody;
import com.nickdev.mensajesapsti_go.util.SessionManager;
import com.nickdev.mensajesapsti_go.data.network.models.LoginRequest;
import com.nickdev.mensajesapsti_go.data.network.models.LoginResponse;
import java.util.Map;
import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CuentaViewModel extends AndroidViewModel {

    private final MutableLiveData<Estudiante> estudianteData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private final SessionManager sessionManager;

    public CuentaViewModel(@NonNull Application application) {
        super(application);
        sessionManager = new SessionManager(application);
        // Cargar datos iniciales desde sesión
        estudianteData.setValue(sessionManager.getEstudiante());
    }

    public LiveData<Estudiante> getEstudianteData() { return estudianteData; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }

    private final MutableLiveData<String> passwordMessage = new MutableLiveData<>();
    public LiveData<String> getPasswordMessage() { return passwordMessage; }

    public void clearPasswordMessage() { passwordMessage.setValue(null); }
    // Subir y actualizar foto
    public void updateProfileImage(Uri imageUri) {
        isLoading.setValue(true);
        Context context = getApplication().getApplicationContext();

        // 1. Preparar archivo
        InputStreamRequestBody requestFile = new InputStreamRequestBody(context.getContentResolver(), imageUri);
        MultipartBody.Part body = MultipartBody.Part.createFormData("file", "profile.jpg", requestFile);

        ApiService api = ApiClient.getPrivateClient(context);

        // 2. Subir imagen al servidor
        api.uploadFile(body).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String newUrl = response.body().get("url");
                    // 3. Actualizar el perfil del estudiante con la nueva URL
                    actualizarUrlEnPerfil(newUrl);
                } else {
                    isLoading.setValue(false);
                    Toast.makeText(context, "Error al subir imagen", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                isLoading.setValue(false);
                Toast.makeText(context, "Fallo de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void actualizarUrlEnPerfil(String newUrl) {
        Estudiante current = estudianteData.getValue();
        if (current == null) return;

        UpdateEstudianteRequest request = new UpdateEstudianteRequest();
        request.setFotoUrl(newUrl); // Asegúrate de agregar setFotoUrl en UpdateEstudianteRequest

        ApiService api = ApiClient.getPrivateClient(getApplication());
        api.updateEstudiante(current.getId(), request).enqueue(new Callback<Estudiante>() {
            @Override
            public void onResponse(Call<Estudiante> call, Response<Estudiante> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    Estudiante actualizado = response.body();
                    // IMPORTANTE: Actualizar sesión local
                    // Necesitarás el token actual, SessionManager debería permitir obtenerlo para guardarlo de nuevo
                    String token = sessionManager.getAuthToken();
                    sessionManager.saveSession(actualizado, token);

                    estudianteData.setValue(actualizado);
                    Toast.makeText(getApplication(), "Foto actualizada", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Estudiante> call, Throwable t) {
                isLoading.setValue(false);
                Toast.makeText(getApplication(), "Error al actualizar perfil", Toast.LENGTH_SHORT).show();
            }
        });
    }
    public void changePassword(String oldPass, String newPass) {
        Estudiante current = estudianteData.getValue();
        if (current == null) return;

        isLoading.setValue(true);

        // 1. Verificar contraseña antigua (Truco: intentar loguearse)
        // Usamos ApiClient Público para login
        ApiService apiAuth = ApiClient.getPublicClient();
        LoginRequest loginCheck = new LoginRequest(current.getCorreo(), oldPass);

        apiAuth.loginEstudiante(loginCheck).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful()) {
                    // ¡Contraseña antigua correcta! Procedemos a cambiarla.
                    realizarCambioContrasenia(current.getId(), newPass);
                } else {
                    isLoading.setValue(false);
                    passwordMessage.setValue("La contraseña actual es incorrecta");
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                isLoading.setValue(false);
                passwordMessage.setValue("Error de conexión: " + t.getMessage());
            }
        });
    }

    private void realizarCambioContrasenia(int id, String newPass) {
        UpdateEstudianteRequest request = new UpdateEstudianteRequest();
        request.setPassword(newPass); // Solo enviamos el campo password

        ApiService apiPrivate = ApiClient.getPrivateClient(getApplication());
        apiPrivate.updateEstudiante(id, request).enqueue(new Callback<Estudiante>() {
            @Override
            public void onResponse(Call<Estudiante> call, Response<Estudiante> response) {
                isLoading.setValue(false);
                if (response.isSuccessful()) {
                    passwordMessage.setValue("Contraseña cambiada exitosamente");
                } else {
                    passwordMessage.setValue("Error al actualizar: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Estudiante> call, Throwable t) {
                isLoading.setValue(false);
                passwordMessage.setValue("Fallo de red al actualizar");
            }
        });
    }

    public void logout() {
        sessionManager.logoutUser();
    }
}