package com.nickdev.mensajesapsti_go.service;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log; // Importante
import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.nickdev.mensajesapsti.R;
import com.nickdev.mensajesapsti_go.ui.activity.MainActivity;

import java.util.Random;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d("FCM_DEBUG", "¡NUEVO TOKEN GENERADO!: " + token);
        // Aquí deberías guardar el token si cambia, pero por ahora solo logueamos
    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        // 1. Verificamos si llegó algo
        Log.d("FCM_DEBUG", "¡MENSAJE RECIBIDO! De: " + remoteMessage.getFrom());

        String titulo = "Nuevo Mensaje";
        String cuerpo = "Tienes una nueva notificación";

        // 2. Revisar si trae notificación estándar
        if (remoteMessage.getNotification() != null) {
            titulo = remoteMessage.getNotification().getTitle();
            cuerpo = remoteMessage.getNotification().getBody();
            Log.d("FCM_DEBUG", "Tipo Notificación: " + titulo + " - " + cuerpo);
        }

        // 3. Revisar si trae datos (Data payload)
        if (remoteMessage.getData().size() > 0) {
            Log.d("FCM_DEBUG", "Payload de Datos: " + remoteMessage.getData());
            if (remoteMessage.getData().containsKey("titulo")) titulo = remoteMessage.getData().get("titulo");
            if (remoteMessage.getData().containsKey("body")) cuerpo = remoteMessage.getData().get("body");
        }

        // 4. Mostrar la alerta
        mostrarNotificacion(titulo, cuerpo);
    }

    private void mostrarNotificacion(String titulo, String cuerpo) {
        Log.d("FCM_DEBUG", "Intentando mostrar notificación visual...");

        String channelId = "canal_notificaciones_apsti";

        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.mipmap.ic_launcher_round)
                .setContentTitle(titulo)
                .setContentText(cuerpo)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "Mensajes APSTI",
                    NotificationManager.IMPORTANCE_HIGH
            );
            manager.createNotificationChannel(channel);
        }

        manager.notify(new Random().nextInt(), builder.build());
        Log.d("FCM_DEBUG", "Notificación enviada al sistema.");
    }
}