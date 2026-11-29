package com.example.phishguard;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface HistoryDao {

    @Insert
    void insert(HistoryEntity entity);

    @Query("SELECT * FROM HistoryEntity ORDER BY timestamp DESC")
    List<HistoryEntity> getAll();

    @Delete
    void delete(HistoryEntity entity);

    @Query("DELETE FROM HistoryEntity")
    void deleteAll();
}