package com.nickdev.mensajesapsti_go.ui.viewmodel;
import android.net.Uri;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class NotificacionViewModel extends ViewModel {

    // Simulación de datos (esto vendría de SharedPreferences o DataStore)
    private final MutableLiveData<Boolean> soundEnabled = new MutableLiveData<>(true);
    private final MutableLiveData<String> ringtoneName = new MutableLiveData<>("Predeterminado");
    private final MutableLiveData<String> vibrationMode = new MutableLiveData<>("Predeterminada");

    // LiveData públicos para que la UI observe
    public LiveData<Boolean> isSoundEnabled() {
        return soundEnabled;
    }

    public LiveData<String> getRingtoneName() {
        return ringtoneName;
    }

    public LiveData<String> getVibrationMode() {
        return vibrationMode;
    }

    // Métodos para actualizar el estado (llamados desde la UI)
    public void setSoundEnabled(boolean isEnabled) {
        soundEnabled.setValue(isEnabled);
        // Aquí se guardaría en SharedPreferences
    }

    public void setRingtone(String name, Uri uri) {
        ringtoneName.setValue(name);
        // Aquí se guardaría la URI en SharedPreferences
    }

    public void setVibrationMode(String mode) {
        vibrationMode.setValue(mode);
        // Aquí se guardaría en SharedPreferences
    }
}