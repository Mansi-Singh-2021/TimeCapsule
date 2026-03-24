package com.example.timecapsule.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.timecapsule.model.Memory;

/**
 * Room Database class for managing Memory entities.
 * This is the main database instance that provides access to DAOs.
 *
 * Database name: memory_database
 * Entities: Memory
 * Version: 1
 */
@Database(entities = {Memory.class}, version = 1, exportSchema = false)
public abstract class MemoryDatabase extends RoomDatabase {

    /**
     * Get the MemoryDao for performing database operations.
     * @return MemoryDao instance
     */
    public abstract MemoryDao memoryDao();

    // Singleton instance
    private static volatile MemoryDatabase instance;

    /**
     * Get the singleton instance of MemoryDatabase.
     * Uses double-checked locking pattern for thread safety.
     *
     * @param context Application context
     * @return MemoryDatabase instance
     */
    public static MemoryDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (MemoryDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            MemoryDatabase.class,
                            "memory_database"
                    )
                    .fallbackToDestructiveMigration() // For development - allows schema changes
                    .build();
                }
            }
        }
        return instance;
    }

    /**
     * Reset the singleton instance (useful for testing).
     */
    public static void resetInstance() {
        instance = null;
    }
}

