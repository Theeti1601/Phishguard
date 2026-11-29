package com.example.phishguard;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

@Entity
public class HistoryEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @NonNull
    public String url = "";

    public boolean isPhishing;

    public long timestamp;
}