package com.nickdev.mensajesapsti_go.data.network;
import android.content.Context;
import com.nickdev.mensajesapsti_go.util.SessionManager; // Tu clase existente

import java.io.IOException;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class AuthInterceptor implements Interceptor {

    private SessionManager sessionManager;

    public AuthInterceptor(Context context) {
        this.sessionManager = new SessionManager(context);
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request.Builder requestBuilder = chain.request().newBuilder();

        // Obtenemos el token guardado (asumiendo que SessionManager tiene este método)
        String token = sessionManager.getAuthToken();

        if (token != null && !token.isEmpty()) {
            // NestJS espera el formato estándar: "Bearer <token>"
            requestBuilder.addHeader("Authorization", "Bearer " + token);
        }

        return chain.proceed(requestBuilder.build());
    }
}