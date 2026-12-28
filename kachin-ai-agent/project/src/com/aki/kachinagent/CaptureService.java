package com.aki.kachinagent;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

public class CaptureService extends Service {
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
                if (nm != null && nm.getNotificationChannel("capture") == null) {
                    nm.createNotificationChannel(new NotificationChannel(
                        "capture", "Screen Capture", NotificationManager.IMPORTANCE_LOW));
                }
                Notification n = new Notification.Builder(this, "capture")
                    .setContentTitle("Kachin AI Agent")
                    .setContentText("Screen Share ဖွင့်ထားပါတယ်")
                    .setSmallIcon(android.R.drawable.ic_menu_camera)
                    .build();
                startForeground(1001, n);
            } else {
                Notification n = new Notification.Builder(this)
                    .setContentTitle("Kachin AI Agent")
                    .setContentText("Screen Share ဖွင့်ထားပါတယ်")
                    .setSmallIcon(android.R.drawable.ic_menu_camera)
                    .build();
                startForeground(1001, n);
            }
        } catch (Exception ignored) {}
        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
