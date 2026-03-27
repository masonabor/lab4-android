package com.example.lab4.viewModel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.lab4.repository.MediaRepository;
import com.example.lab4.ui.model.MediaItemModel;

import java.util.List;


public class MediaViewModel extends AndroidViewModel {

    private MediaRepository repo;

    public MediaViewModel(Application app) {
        super(app);
        repo = new MediaRepository(app);
    }

//    public void createPlaylist(String name) {
//        repo.createPlaylist(name);
//    }

    public LiveData<List<MediaItemModel>> getAllMedia() {
        return repo.getAllMedia();
    }
}