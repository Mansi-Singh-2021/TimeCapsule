package com.example.timecapsule.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.timecapsule.model.Memory;

import java.util.List;

/**
 * Data Access Object (DAO) for Memory entity.
 * Provides methods to interact with the memories table in the database.
 */
@Dao
public interface MemoryDao {

    /**
     * Insert a new memory into the database.
     * @param memory The memory object to insert
     * @return The ID of the inserted memory
     */
    @Insert
    long insertMemory(Memory memory);

    /**
     * Get all memories sorted by date in descending order (latest first).
     * @return List of memories sorted by date (newest to oldest)
     */
    @Query("SELECT * FROM memories ORDER BY date DESC")
    List<Memory> getAllMemoriesSortedByDate();

    /**
     * Update the favorite status of a memory.
     * @param id The ID of the memory
     * @param isFavorite The new favorite status
     */
    @Query("UPDATE memories SET isFavorite = :isFavorite WHERE id = :id")
    void updateFavoriteStatus(int id, boolean isFavorite);

    /**
     * Get a memory by its ID.
     * @param id The memory ID
     * @return The memory object, or null if not found
     */
    @Query("SELECT * FROM memories WHERE id = :id")
    Memory getMemoryById(int id);

    /**
     * Delete a memory from the database.
     * @param memory The memory object to delete
     */
    @Delete
    void deleteMemory(Memory memory);

    /**
     * Delete a memory by its ID.
     * @param id The memory ID
     */
    @Query("DELETE FROM memories WHERE id = :id")
    void deleteMemoryById(int id);

    /**
     * Update an existing memory.
     * @param memory The memory object with updated data
     */
    @Update
    void updateMemory(Memory memory);

    /**
     * Get all favorite memories.
     * @return List of favorite memories
     */
    @Query("SELECT * FROM memories WHERE isFavorite = 1 ORDER BY date DESC")
    List<Memory> getFavoriteMemories();

    /**
     * Get the count of total memories in the database.
     * @return Total count of memories
     */
    @Query("SELECT COUNT(*) FROM memories")
    int getMemoriesCount();
}

