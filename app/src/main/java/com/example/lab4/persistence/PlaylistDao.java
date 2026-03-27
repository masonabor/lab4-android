package com.example.lab4.persistence;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

@Dao
public interface PlaylistDao {

    @Insert
    long insertPlaylist(Playlist playlist);

    @Insert
    long insertMedia(Media media);

    @Insert
    void insertCrossRef(PlaylistMediaCrossRef crossRef);

    @Transaction
    @Query("SELECT * FROM playlists ORDER BY name")
    List<PlaylistWithMedia> getPlaylists();

    @Transaction
    @Query("SELECT * FROM playlists WHERE id = :playlistId")
    PlaylistWithMedia getPlaylist(int playlistId);

    @Query("SELECT * FROM media WHERE uri = :uri LIMIT 1")
    Media findMediaByUri(String uri);

    @Query("DELETE FROM PlaylistMediaCrossRef WHERE playlistId = :playlistId AND mediaId = :mediaId")
    void removeFromPlaylist(int playlistId, int mediaId);
}
