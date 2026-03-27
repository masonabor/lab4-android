package com.example.lab4.persistence;

import androidx.room.Embedded;
import androidx.room.Junction;
import androidx.room.Relation;

import java.util.List;

public class PlaylistWithMedia {
    @Embedded
    public Playlist playlist;

    @Relation(
            parentColumn = "id",
            entityColumn = "id",
            associateBy = @Junction(
                    value = PlaylistMediaCrossRef.class,
                    parentColumn = "playlistId",
                    entityColumn = "mediaId"
            )
    )
    public List<Media> mediaList;
}
