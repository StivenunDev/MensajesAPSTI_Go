package com.nickdev.mensajesapsti_go.data.network.models;

import com.google.gson.annotations.SerializedName;
import com.nickdev.mensajesapsti_go.data.model.Estudiante;

public class LoginResponse {

    @SerializedName("access_token")
    private String access_token;

    @SerializedName("user")
    private Estudiante estudiante;

    // Getters
    public String getAccessToken() {
        return access_token;
    }
    public Estudiante getEstudiante() {
        return estudiante;
    }
}