package com.example.lab4.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.lab4.persistence.Media;
import com.example.lab4.persistence.Playlist;
import com.example.lab4.persistence.PlaylistDao;
import com.example.lab4.persistence.PlaylistMediaCrossRef;

@Database(
        entities = {
                Playlist.class,
                Media.class,
                PlaylistMediaCrossRef.class
        },
        version = 1
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract PlaylistDao playlistDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            INSTANCE = Room.databaseBuilder(
                    context.getApplicationContext(),
                    AppDatabase.class,
                    "player_db"
            ).build();
        }
        return INSTANCE;
    }
}