package com.example.lab4.viewModel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;

import com.example.lab4.repository.MediaRepository;


public class MediaViewModel extends AndroidViewModel {

    private MediaRepository repo;

    public MediaViewModel(Application app) {
        super(app);
        repo = new MediaRepository(app);
    }

    public void createPlaylist(String name) {
        repo.createPlaylist(name);
    }
}