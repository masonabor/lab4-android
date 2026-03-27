package com.example.lab4.utils;

import android.content.Context;
import android.content.Intent;

import com.example.lab4.service.PlayerService;

public final class IntentUtils {

    private IntentUtils() {}

    public static void playAudio(Context context, String uri) {
        Intent intent = new Intent(context, PlayerService.class);
        intent.setAction(PlayerService.ACTION_PLAY);
        intent.putExtra(PlayerService.EXTRA_URI, uri);
        context.startForegroundService(intent);
    }
}
