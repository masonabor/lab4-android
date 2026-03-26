package com.example.lab4.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;

import com.example.lab4.R;

public class PlayerService extends Service {

    public static final String ACTION_PLAY = "ACTION_PLAY";
    public static final String ACTION_PAUSE = "ACTION_PAUSE";
    public static final String ACTION_RESUME = "ACTION_RESUME";
    public static final String ACTION_STOP = "ACTION_STOP";
    public static final String EXTRA_URI = "EXTRA_URI";

    private ExoPlayer player;

    @Override
    public void onCreate() {
        super.onCreate();
        player = new ExoPlayer.Builder(this).build();
        startForeground(1, createNotification());
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        if (intent != null && ACTION_PLAY.equals(intent.getAction())) {

            String uri = intent.getStringExtra(EXTRA_URI);

            MediaItem item = MediaItem.fromUri(uri);
            player.setMediaItem(item);
            player.prepare();
            player.play();
        }

        String action;
        if (intent != null) {
            action = intent.getAction();
        } else {
            action = null;
        }

        if (ACTION_PAUSE.equals(action)) {
            player.pause();
        }

        if (ACTION_RESUME.equals(action)) {
            player.play();
        }

        if (ACTION_STOP.equals(action)) {
            player.stop();
        }

        return START_STICKY;
    }



    private Notification createNotification() {
        String channelId = "player_channel";

        NotificationChannel channel = new NotificationChannel(
                channelId,
                "Player",
                NotificationManager.IMPORTANCE_LOW
        );

        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(channel);

        return new NotificationCompat.Builder(this, channelId)
                .setContentTitle("Playing media")
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .build();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (player != null) player.release();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}