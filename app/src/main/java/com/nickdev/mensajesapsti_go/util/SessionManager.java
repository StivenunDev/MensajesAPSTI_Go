package com.nickdev.mensajesapsti_go.util;
import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.nickdev.mensajesapsti_go.data.model.Estudiante;

public class SessionManager {

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;
    private final Gson gson;

    // Nombre del archivo de preferencias compartidas
    private static final String PREF_NAME = "AppSession";

    // Claves para los datos
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_ESTUDIANTE = "estudianteData";
    private static final String KEY_AUTH_TOKEN = "authToken";

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
        gson = new Gson();
    }

    /**
     * Guarda la sesión del usuario al iniciar sesión.
     * @param estudiante Objeto estudiante recibido del backend
     * @param token Token JWT recibido del backend
     */
    public void saveSession(Estudiante estudiante, String token) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_AUTH_TOKEN, token);

        // Convertir el objeto Estudiante a JSON para guardarlo
        String estudianteJson = gson.toJson(estudiante);
        editor.putString(KEY_ESTUDIANTE, estudianteJson);

        editor.apply();
    }

    /**
     * Comprueba si el usuario ya ha iniciado sesión.
     */
    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    /**
     * Recupera los datos del estudiante guardados.
     */
    public Estudiante getEstudiante() {
        String estudianteJson = prefs.getString(KEY_ESTUDIANTE, null);
        if (estudianteJson != null) {
            return gson.fromJson(estudianteJson, Estudiante.class);
        }
        return null;
    }

    /**
     * Recupera el Token de autenticación.
     * Úsalo en tu AuthInterceptor.
     */
    public String getAuthToken() {
        return prefs.getString(KEY_AUTH_TOKEN, null);
    }

    /**
     * Cierra la sesión del usuario.
     */
    public void logoutUser() {
        editor.clear();
        editor.apply();
    }
    public int getUserId() {
        Estudiante estudiante = getEstudiante();
        if (estudiante != null) {
            return estudiante.getId(); // Accede al ID definido en tu modelo Estudiante
        }
        return -1; // Retorno de seguridad si no hay sesión
    }
}