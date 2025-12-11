package com.nickdev.mensajesapsti_go.data.network;

import android.content.Context;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor; // Recomendado para ver logs
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    // CAMBIA ESTO POR TU IP REAL
    private static final String BASE_URL = "http://192.168.1.40:3000/";

    private static Retrofit retrofitPublic = null;
    private static Retrofit retrofitPrivate = null;

    /**
     * 1. Cliente PÚBLICO
     * Úsalo para: Login, Registro, Recuperar contraseña.
     * No envía token.
     */
    public static ApiService getPublicClient() {
        if (retrofitPublic == null) {
            // Interceptor de Logs (Opcional pero muy útil para ver errores)
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .build();

            retrofitPublic = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofitPublic.create(ApiService.class);
    }

    public static ApiService getPrivateClient(Context context) {
        // Reconstruimos el cliente para asegurar que el contexto (y el token) estén frescos
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(new AuthInterceptor(context)) // <--- Aquí va tu token
                .addInterceptor(logging)
                .build();

        retrofitPrivate = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        return retrofitPrivate.create(ApiService.class);
    }
}