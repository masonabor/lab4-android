package com.example.lab4.ui.model;

import java.util.Objects;

public class MediaItemModel {
    public long id;
    public String uri;
    public String name;
    public String type;
    public String mimeType;
    public long durationMs;
    public String artist;
    public String album;
    public String artworkUri;
    public boolean fromInternet;

    public boolean isAudio() {
        return "audio".equals(type);
    }

    public boolean isVideo() {
        return "video".equals(type);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof MediaItemModel)) return false;
        MediaItemModel other = (MediaItemModel) obj;
        return Objects.equals(uri, other.uri);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uri);
    }
}
