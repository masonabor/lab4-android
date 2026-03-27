package com.example.lab4.viewModel;

import android.app.Application;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.lab4.repository.MediaRepository;
import com.example.lab4.ui.model.MediaItemModel;

import java.util.List;

public class MediaViewModel extends AndroidViewModel {

    private final MediaRepository repository;

    public MediaViewModel(@NonNull Application application) {
        super(application);
        repository = new MediaRepository(application);
    }

    public LiveData<List<MediaItemModel>> getAllMedia() {
        return repository.getAllMedia();
    }

    public LiveData<List<MediaItemModel>> getAudioMedia() {
        return repository.getAudioMedia();
    }

    public LiveData<List<MediaItemModel>> getVideoMedia() {
        return repository.getVideoMedia();
    }

    public MediaItemModel buildRemoteItem(String url, String name) {
        return repository.buildRemoteItem(url, name);
    }
}
