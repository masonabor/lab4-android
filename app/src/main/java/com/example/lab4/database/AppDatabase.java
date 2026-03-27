package com.example.lab4.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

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
        version = 2
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract PlaylistDao playlistDao();

    private static volatile AppDatabase INSTANCE;

    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase supportSQLiteDatabase) {
            supportSQLiteDatabase.execSQL("ALTER TABLE media ADD COLUMN name TEXT");
        }
    };

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class, "player_db"
                        )
                        .addMigrations(MIGRATION_1_2)
                        .build();
            }
        }
        return INSTANCE;
    }
}