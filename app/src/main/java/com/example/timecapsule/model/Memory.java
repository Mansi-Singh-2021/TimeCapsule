package com.example.timecapsule.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * Memory entity class for Room Database.
 * Represents a memory with image, caption, date, and favorite status.
 */
@Entity(tableName = "memories")
public class Memory {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String imageUri;
    private String caption;
    private String date;
    private boolean isFavorite;

    /**
     * Default constructor for Room
     */
    public Memory() {
        this.isFavorite = false;
    }

    /**
     * Constructor with all fields
     */
    @Ignore
    public Memory(String imageUri, String caption, String date) {
        this.imageUri = imageUri;
        this.caption = caption;
        this.date = date;
        this.isFavorite = false;
    }

    /**
     * Constructor with all fields including favorite status
     */
    @Ignore
    public Memory(String imageUri, String caption, String date, boolean isFavorite) {
        this.imageUri = imageUri;
        this.caption = caption;
        this.date = date;
        this.isFavorite = isFavorite;
    }

    // ============ Getters and Setters ============

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }

    public String getCaption() {
        return caption;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }

    @Override
    public String toString() {
        return "Memory{" +
                "id=" + id +
                ", imageUri='" + imageUri + '\'' +
                ", caption='" + caption + '\'' +
                ", date='" + date + '\'' +
                ", isFavorite=" + isFavorite +
                '}';
    }
}

