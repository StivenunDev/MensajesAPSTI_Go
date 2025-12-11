package com.nickdev.mensajesapsti_go.data.model.api;

import com.google.gson.annotations.SerializedName;

public class UpdateEstudianteRequest {
    @SerializedName("nombres")
    private String nombres;

    @SerializedName("apellidos")
    private String apellidos;

    @SerializedName("password")
    private String password;

    // --- AGREGADO: Campo para la foto ---
    @SerializedName("fotoUrl")
    private String fotoUrl;

    public UpdateEstudianteRequest() {}

    public void setNombres(String nombres) { this.nombres = nombres; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public void setPassword(String password) { this.password = password; }

    // --- AGREGADO: Setter para la foto ---
    public void setFotoUrl(String fotoUrl) { this.fotoUrl = fotoUrl; }
}