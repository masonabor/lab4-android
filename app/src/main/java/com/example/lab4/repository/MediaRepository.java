package com.example.lab4.repository;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.lab4.ui.model.MediaItemModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MediaRepository {

    private final Context context;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public MediaRepository(Context context) {
        this.context = context.getApplicationContext();
    }

    public LiveData<List<MediaItemModel>> getAllMedia() {
        MutableLiveData<List<MediaItemModel>> liveData = new MutableLiveData<>();
        executor.execute(() -> {
            List<MediaItemModel> result = new ArrayList<>();
            result.addAll(loadAudioMedia());
            result.addAll(loadVideoMedia());
            liveData.postValue(result);
        });
        return liveData;
    }

    public LiveData<List<MediaItemModel>> getAudioMedia() {
        MutableLiveData<List<MediaItemModel>> liveData = new MutableLiveData<>();
        executor.execute(() -> liveData.postValue(loadAudioMedia()));
        return liveData;
    }

    public LiveData<List<MediaItemModel>> getVideoMedia() {
        MutableLiveData<List<MediaItemModel>> liveData = new MutableLiveData<>();
        executor.execute(() -> liveData.postValue(loadVideoMedia()));
        return liveData;
    }

    public MediaItemModel buildRemoteItem(String url, String name) {
        MediaItemModel item = new MediaItemModel();
        item.id = -1;
        item.uri = url;
        item.name = (name == null || name.isBlank()) ? extractNameFromUrl(url) : name;
        item.type = detectTypeByUri(url);
        item.mimeType = item.isAudio() ? "audio/*" : "video/*";
        item.durationMs = 0L;
        item.artist = "Internet";
        item.album = "";
        item.artworkUri = null;
        item.fromInternet = true;
        return item;
    }

    public MediaItemModel buildItemFromUri(Uri uri, String forcedType) {
        MediaItemModel item = new MediaItemModel();
        item.id = -1;
        item.uri = uri.toString();
        item.name = uri.getLastPathSegment() != null ? uri.getLastPathSegment() : "Selected file";
        item.type = forcedType != null ? forcedType : detectTypeByUri(uri.toString());
        item.mimeType = item.isAudio() ? "audio/*" : "video/*";
        item.durationMs = 0L;
        item.artist = "Unknown artist";
        item.album = "";
        return item;
    }


    private List<MediaItemModel> loadAudioMedia() {
        List<MediaItemModel> result = new ArrayList<>();
        ContentResolver resolver = context.getContentResolver();
        Uri collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;

        String[] projection = new String[]{
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.DISPLAY_NAME,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.ALBUM,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.MIME_TYPE,
                MediaStore.Audio.Media.ALBUM_ID
        };

        String selection = MediaStore.Audio.Media.IS_MUSIC + " != 0";
        String sortOrder = MediaStore.Audio.Media.TITLE + " COLLATE NOCASE ASC";

        try (Cursor cursor = resolver.query(collection, projection, selection, null, sortOrder)) {
            if (cursor == null) return result;

            int idIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID);
            int nameIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME);
            int titleIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE);
            int artistIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST);
            int albumIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM);
            int durationIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION);
            int mimeIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE);
            int albumIdIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID);

            while (cursor.moveToNext()) {
                long id = cursor.getLong(idIndex);
                long albumId = cursor.getLong(albumIdIndex);
                Uri contentUri = ContentUris.withAppendedId(collection, id);

                MediaItemModel item = new MediaItemModel();
                item.id = id;
                item.uri = contentUri.toString();
                String title = cursor.getString(titleIndex);
                item.name = title != null && !title.isBlank() ? title : cursor.getString(nameIndex);
                item.type = "audio";
                item.mimeType = cursor.getString(mimeIndex);
                item.durationMs = cursor.getLong(durationIndex);
                item.artist = cursor.getString(artistIndex);
                item.album = cursor.getString(albumIndex);
                item.artworkUri = ContentUris.withAppendedId(Uri.parse("content://media/external/audio/albumart"), albumId).toString();
                result.add(item);
            }
        }

        return result;
    }

    private List<MediaItemModel> loadVideoMedia() {
        List<MediaItemModel> result = new ArrayList<>();
        ContentResolver resolver = context.getContentResolver();
        Uri collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;

        String[] projection = new String[]{
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.DURATION,
                MediaStore.Video.Media.MIME_TYPE
        };

        String sortOrder = MediaStore.Video.Media.DISPLAY_NAME + " COLLATE NOCASE ASC";

        try (Cursor cursor = resolver.query(collection, projection, null, null, sortOrder)) {
            if (cursor == null) return result;

            int idIndex = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID);
            int nameIndex = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME);
            int durationIndex = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION);
            int mimeIndex = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE);

            while (cursor.moveToNext()) {
                long id = cursor.getLong(idIndex);
                Uri contentUri = ContentUris.withAppendedId(collection, id);

                MediaItemModel item = new MediaItemModel();
                item.id = id;
                item.uri = contentUri.toString();
                item.name = cursor.getString(nameIndex);
                item.type = "video";
                item.mimeType = cursor.getString(mimeIndex);
                item.durationMs = cursor.getLong(durationIndex);
                item.artist = null;
                item.album = null;
                item.artworkUri = null;
                result.add(item);
            }
        }

        return result;
    }

    private String detectTypeByUri(String value) {
        String lower = value == null ? "" : value.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".mp4") || lower.contains("video")) {
            return "video";
        }
        return "audio";
    }

    private String extractNameFromUrl(String url) {
        if (url == null || url.isBlank()) return "Remote media";
        int slash = url.lastIndexOf('/');
        return slash >= 0 && slash < url.length() - 1 ? url.substring(slash + 1) : "Remote media";
    }
}
