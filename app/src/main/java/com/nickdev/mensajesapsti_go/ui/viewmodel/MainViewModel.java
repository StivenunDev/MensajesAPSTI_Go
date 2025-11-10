package com.nickdev.mensajesapsti_go.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.nickdev.mensajesapsti_go.data.model.Adjunto;
import com.nickdev.mensajesapsti_go.data.model.Mensaje;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MainViewModel extends ViewModel {

    // Lista de mensajes (privada)
    private final MutableLiveData<List<Mensaje>> messagesList = new MutableLiveData<>();
    // Estado de selección (privado)
    private final MutableLiveData<Boolean> isSelectionMode = new MutableLiveData<>(false);

    public MainViewModel() {
        loadMessages(); // Cargar datos de prueba al iniciar
    }

    // --- LiveData Públicos (para que la Activity observe) ---

    public LiveData<List<Mensaje>> getMessages() {
        return messagesList;
    }

    public LiveData<Boolean> getIsSelectionMode() {
        return isSelectionMode;
    }

    // --- Lógica de Negocio ---

    public void loadMessages() {
        // Datos de prueba (simulando la respuesta del backend v2)
        Adjunto adj1 = new Adjunto("horario.pdf", "https://link.com/horario", "application/pdf");
        Adjunto adj2 = new Adjunto("evaluacion.jpg", "https://link.com/eval", "image/jpeg");

        List<Mensaje> testData = new ArrayList<>();
        testData.add(new Mensaje(1, "Aviso de Matrícula 2026-I",
                "Se informa a todos...", "09/11/2025 10:00 am", null));

        testData.add(new Mensaje(2, "Cambio de Aulas - Ciclo V",
                "El curso de Programación Avanzada...", "08/11/2025 03:30 pm", Arrays.asList(adj1)));

        testData.add(new Mensaje(3, "Convocatoria a Becas",
                "Revisa los requisitos...", "07/11/2025 11:45 am", Arrays.asList(adj1, adj2)));

        messagesList.setValue(testData);
    }

    // Inicia el modo selección
    public void enableSelectionMode() {
        isSelectionMode.setValue(true);
    }

    // Desactiva el modo selección
    public void disableSelectionMode() {
        isSelectionMode.setValue(false);
    }

    // Lógica de búsqueda (filtro)
    public void filterMessages(String query) {
        // - "buscar un mensaje por titulo de mensaje, nombre de archivo, o alguna palabra"
        if (query.isEmpty()) {
            loadMessages(); // Resetea si la búsqueda está vacía
            return;
        }

        List<Mensaje> originalList = messagesList.getValue();
        if (originalList == null) return;

        List<Mensaje> filteredList = new ArrayList<>();
        String lowerCaseQuery = query.toLowerCase();

        for (Mensaje msg : originalList) {
            // 1. Buscar por título
            if (msg.getTitulo().toLowerCase().contains(lowerCaseQuery)) {
                filteredList.add(msg);
                continue;
            }

            // 2. Buscar por contenido (cuerpo)
            // "para filtrar por contenido del mensaje el texto ingresado debería estar completamente en minúsculas"
            if (msg.getContenido().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(msg);
                continue;
            }

            // 3. Buscar por nombre de archivo
            if (msg.getAdjuntos() != null) {
                for (Adjunto att : msg.getAdjuntos()) {
                    if (att.getNombre().toLowerCase().contains(lowerCaseQuery)) {
                        filteredList.add(msg);
                        break; // Añade el mensaje solo una vez
                    }
                }
            }
        }
        messagesList.setValue(filteredList);
    }
}