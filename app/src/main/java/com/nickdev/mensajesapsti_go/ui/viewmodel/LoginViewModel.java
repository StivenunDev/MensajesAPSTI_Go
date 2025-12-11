package com.nickdev.mensajesapsti_go.ui.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.nickdev.mensajesapsti_go.data.network.ApiClient;
import com.nickdev.mensajesapsti_go.data.network.ApiService;
import com.nickdev.mensajesapsti_go.data.network.models.LoginRequest;
import com.nickdev.mensajesapsti_go.data.network.models.LoginResponse;
import com.nickdev.mensajesapsti_go.util.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginViewModel extends AndroidViewModel {

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> loginError = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loginSuccess = new MutableLiveData<>();

    private final ApiService apiService;
    private final SessionManager sessionManager;

    public LoginViewModel(@NonNull Application application) {
        super(application);

        // CORRECCIÓN AQUÍ: Usamos getPublicClient() porque para el login no necesitamos enviar token.
        apiService = ApiClient.getPublicClient();

        sessionManager = new SessionManager(application);
    }

    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getLoginError() { return loginError; }
    public LiveData<Boolean> getLoginSuccess() { return loginSuccess; }

    public void login(String correo, String password) {
        isLoading.setValue(true);

        LoginRequest request = new LoginRequest(correo, password);

        apiService.loginEstudiante(request).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                isLoading.setValue(false);

                if (response.isSuccessful() && response.body() != null) {
                    // Guardar sesión
                    String token = response.body().getAccessToken();

                    if (response.body().getEstudiante() != null) {
                        sessionManager.saveSession(response.body().getEstudiante(), token);
                        loginSuccess.setValue(true);
                    } else {
                        loginError.setValue("Error: No se recibieron datos del usuario.");
                    }

                } else {
                    if (response.code() == 401) {
                        loginError.setValue("Correo o contraseña incorrectos.");
                    } else {
                        loginError.setValue("Error en el servidor: " + response.code());
                    }
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                isLoading.setValue(false);
                loginError.setValue("Fallo de conexión: " + t.getMessage());
            }
        });
    }
}