package com.example.lab4.persistence;

import androidx.room.Entity;
import androidx.room.ForeignKey;

@Entity(
        primaryKeys = {"playlistId", "mediaId"},
        foreignKeys = {
                @ForeignKey(
                        entity = Playlist.class,
                        parentColumns = "id",
                        childColumns = "playlistId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Media.class,
                        parentColumns = "id",
                        childColumns = "mediaId",
                        onDelete = ForeignKey.CASCADE
                )
        }
)
public class PlaylistMediaCrossRef {

    public int playlistId;
    public int mediaId;
}