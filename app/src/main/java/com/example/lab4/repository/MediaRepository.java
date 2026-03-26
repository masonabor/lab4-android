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
            List<MediaItemModel> list = new ArrayList<>();
            ContentResolver resolver = context.getContentResolver();
            Uri collection = MediaStore.Files.getContentUri("external");

            String selection = MediaStore.Files.FileColumns.MIME_TYPE + "=? OR " +
                    MediaStore.Files.FileColumns.MIME_TYPE + "=?";
            String[] selectionArgs = new String[]{"audio/mpeg", "video/mp4"};

            Cursor cursor = resolver.query(collection, null, selection, selectionArgs, null);
            if (cursor != null) {
                int nameIndex = cursor.getColumnIndex(MediaStore.Files.FileColumns.DISPLAY_NAME);
                int idIndex = cursor.getColumnIndex(MediaStore.Files.FileColumns._ID);
                int mimeIndex = cursor.getColumnIndex(MediaStore.Files.FileColumns.MIME_TYPE);

                while (cursor.moveToNext()) {
                    MediaItemModel item = new MediaItemModel();
                    long id = cursor.getLong(idIndex);
                    String mime = cursor.getString(mimeIndex);
                    Uri contentUri = ContentUris.withAppendedId(collection, id);

                    item.uri = contentUri.toString();
                    item.name = cursor.getString(nameIndex);
                    item.type = mime.startsWith("audio") ? "audio" : "video";

                    list.add(item);
                }
                cursor.close();
            }

            liveData.postValue(list);
        });

        return liveData;
    }
}