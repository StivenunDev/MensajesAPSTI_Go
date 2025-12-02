package com.nickdev.mensajesapsti_go.data.network;
import com.nickdev.mensajesapsti_go.data.model.Estudiante;
import com.nickdev.mensajesapsti_go.data.model.api.UpdateEstudianteRequest;
import com.nickdev.mensajesapsti_go.data.network.models.LoginRequest;
import com.nickdev.mensajesapsti_go.data.network.models.LoginResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface ApiService {

    // Auth
    @POST("api/v1/auth/login/estudiante")
    Call<LoginResponse> loginEstudiante(@Body LoginRequest request);

    // Perfil
    @GET("api/v1/estudiante/{id}")
    Call<Estudiante> getPerfil(@Path("id") int id);

    @PATCH("api/v1/estudiante/{id}")
    Call<Estudiante> updatePerfil(@Path("id") int id, @Body UpdateEstudianteRequest datos);

}
