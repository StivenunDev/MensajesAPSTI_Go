package com.nickdev.mensajesapsti_go.data.model.api;

import com.google.gson.annotations.SerializedName;
import java.util.Map;

public class RegistrarDispositivoRequest {

    @SerializedName("token")
    private String token;

    @SerializedName("proveedor")
    private String proveedor; // "FCM"

    @SerializedName("tipo")
    private String tipo;      // "android"

    // Usamos un Map para que Gson lo convierta a JSON automáticamente para la columna 'metadata'
    @SerializedName("metadata")
    private Map<String, String> metadata;

    public RegistrarDispositivoRequest(String token, Map<String, String> metadata) {
        this.token = token;
        this.proveedor = "FCM";
        this.tipo = "android";
        this.metadata = metadata;
    }
}