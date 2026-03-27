package com.example.lab4.persistence;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "media")
public class Media {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String uri;
    public String name;
    public String type;
}
