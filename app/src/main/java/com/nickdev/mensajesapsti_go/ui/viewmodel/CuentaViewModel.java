package com.nickdev.mensajesapsti_go.ui.viewmodel;

import android.net.Uri;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class CuentaViewModel extends ViewModel {

    // LiveData para el resultado del cambio de contraseña
    private final MutableLiveData<String> passwordChangeResult = new MutableLiveData<>();

    // LiveData para la URI de la imagen de perfil seleccionada
    private final MutableLiveData<Uri> profileImageUri = new MutableLiveData<>();

    public LiveData<String> getPasswordChangeResult() {
        return passwordChangeResult;
    }

    public LiveData<Uri> getProfileImageUri() {
        return profileImageUri;
    }

    /**
     * Lógica para cambiar la contraseña.
     *
     */
    public void changePassword(String oldPass, String newPass, String confirmPass) {
        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            passwordChangeResult.setValue("Error: Todos los campos son requeridos.");
            return;
        }

        // - "si la contraseña nueva coninside en ambos editext"
        if (!newPass.equals(confirmPass)) {
            passwordChangeResult.setValue("Error: Las nuevas contraseñas no coinciden.");
            return;
        }

        // --- SIMULACIÓN DE LÓGICA DE BACKEND ---
        // En una app real, aquí llamarías a un repositorio.
        if (oldPass.equals("12345")) { // Simulación de contraseña antigua correcta
            passwordChangeResult.setValue("Contraseña cambiada exitosamente.");
        } else {
            passwordChangeResult.setValue("Error: La contraseña antigua es incorrecta.");
        }
        // ------------------------------------
    }

    /**
     * Actualiza la URI de la imagen de perfil
     */
    public void setNewProfileImageUri(Uri uri) {
        profileImageUri.setValue(uri);
        // Aquí también se llamaría a un repositorio para subir la imagen al backend.
    }
}