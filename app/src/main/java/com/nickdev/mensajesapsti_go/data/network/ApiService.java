package com.nickdev.mensajesapsti_go.data.network;
import com.nickdev.mensajesapsti_go.data.model.Estudiante;
import com.nickdev.mensajesapsti_go.data.model.Mensaje;
import com.nickdev.mensajesapsti_go.data.model.api.RegistrarDispositivoRequest;
import com.nickdev.mensajesapsti_go.data.model.api.UpdateEstudianteRequest;
import com.nickdev.mensajesapsti_go.data.network.models.LoginRequest;
import com.nickdev.mensajesapsti_go.data.network.models.LoginResponse;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;

public interface ApiService {

    @POST("api/v1/auth/login/estudiantes")
    Call<LoginResponse> loginEstudiante(@Body LoginRequest request);

    // --- DISPOSITIVOS (Notificaciones) ---
    // AQUÍ ESTÁ EL MÉTODO QUE FALTABA O ESTABA INCORRECTO
    @POST("api/v1/dispositivos")
    Call<Void> registrarDispositivo(@Body RegistrarDispositivoRequest request);

    // --- PERFIL DE ESTUDIANTE ---
    @GET("api/v1/estudiantes/{id}")
    Call<Estudiante> getPerfil(@Path("id") int id);

    @PATCH("api/v1/estudiantes/{id}")
    Call<Estudiante> updateEstudiante(@Path("id") int id, @Body UpdateEstudianteRequest datos);

    // --- MENSAJES ---
    @GET("api/v1/estudiantes/{id}/mensajes")
    Call<List<Mensaje>> getMensajesEstudiante(@Path("id") int idEstudiante);

    // --- ARCHIVOS ---
    @Multipart
    @POST("api/v1/files/upload")
    Call<Map<String, String>> uploadFile(@Part MultipartBody.Part file);
}


