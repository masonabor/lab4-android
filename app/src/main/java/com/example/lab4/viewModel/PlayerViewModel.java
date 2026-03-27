package com.example.lab4.viewModel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.lab4.ui.model.MediaItemModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PlayerViewModel extends ViewModel {

    private final MutableLiveData<MediaItemModel> currentItem = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isPlaying = new MutableLiveData<>(false);
    private final MutableLiveData<List<MediaItemModel>> queue = new MutableLiveData<>(new ArrayList<>());
    private int currentIndex = -1;

    public LiveData<MediaItemModel> getCurrentItem() {
        return currentItem;
    }

    public LiveData<Boolean> getIsPlaying() {
        return isPlaying;
    }

    public LiveData<List<MediaItemModel>> getQueue() {
        return queue;
    }

    public void playSingle(MediaItemModel item) {
        List<MediaItemModel> newQueue = new ArrayList<>();
        newQueue.add(item);
        queue.setValue(newQueue);
        currentIndex = 0;
        currentItem.setValue(item);
        isPlaying.setValue(true);
    }

    public void setQueue(List<MediaItemModel> items, int startIndex) {
        if (items == null || items.isEmpty()) return;
        queue.setValue(new ArrayList<>(items));
        currentIndex = Math.max(0, Math.min(startIndex, items.size() - 1));
        currentItem.setValue(items.get(currentIndex));
        isPlaying.setValue(true);
    }

    public MediaItemModel next() {
        List<MediaItemModel> items = queue.getValue();
        if (items == null || items.isEmpty()) return null;
        currentIndex = (currentIndex + 1) % items.size();
        MediaItemModel item = items.get(currentIndex);
        currentItem.setValue(item);
        isPlaying.setValue(true);
        return item;
    }

    public MediaItemModel previous() {
        List<MediaItemModel> items = queue.getValue();
        if (items == null || items.isEmpty()) return null;
        currentIndex = (currentIndex - 1 + items.size()) % items.size();
        MediaItemModel item = items.get(currentIndex);
        currentItem.setValue(item);
        isPlaying.setValue(true);
        return item;
    }

    public void shuffle() {
        List<MediaItemModel> items = queue.getValue();
        if (items == null || items.size() < 2) return;
        MediaItemModel current = currentItem.getValue();
        List<MediaItemModel> copy = new ArrayList<>(items);
        Collections.shuffle(copy);
        queue.setValue(copy);
        currentIndex = current == null ? 0 : Math.max(0, copy.indexOf(current));
    }

    public void setPlaying(boolean playing) {
        isPlaying.setValue(playing);
    }
}
