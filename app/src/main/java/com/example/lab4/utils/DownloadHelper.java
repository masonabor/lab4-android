package com.example.lab4.utils;

import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Environment;

public class DownloadHelper {
    public static void download(Context context, String url, String name, boolean video) {
        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));

        if (video) {
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_MOVIES, name);
        } else {
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_MUSIC, name);
        }

        DownloadManager manager = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
        manager.enqueue(request);
    }
}