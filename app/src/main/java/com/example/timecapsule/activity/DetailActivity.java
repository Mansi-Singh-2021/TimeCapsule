package com.example.timecapsule.activity;

import android.app.AlertDialog;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.timecapsule.R;
import com.example.timecapsule.database.MemoryDatabase;
import com.example.timecapsule.model.Memory;

/**
 * DetailActivity displays detailed view of a single memory.
 * Shows full image, caption, date, and favorite status.
 * Allows user to toggle favorite status and delete the memory.
 * Receives memory data via Intent extras from RecyclerView item click.
 */
public class DetailActivity extends AppCompatActivity {

    private Memory currentMemory;
    private MemoryDatabase database;

    // UI Components
    private ImageView imageViewMemory;
    private TextView textMemoryCaption;
    private TextView textMemoryDate;
    private ImageButton buttonFavorite;
    private Button buttonDelete;
    private Button buttonEdit;
    private Button buttonBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize database
        database = MemoryDatabase.getInstance(this);

        // Initialize UI components
        initializeUI();

        // Get memory ID from intent
        int memoryId = getIntent().getIntExtra("memory_id", -1);
        if (memoryId != -1) {
            loadMemory(memoryId);
        } else {
            // If no ID, try to load data from intent extras
            loadMemoryFromIntentExtras();
        }

        // Setup button listeners
        setupButtonListeners();
    }

    /**
     * Initialize all UI components from layout
     */
    private void initializeUI() {
        imageViewMemory = findViewById(R.id.image_memory_detail);
        textMemoryCaption = findViewById(R.id.text_memory_caption);
        textMemoryDate = findViewById(R.id.text_memory_date);
        buttonFavorite = findViewById(R.id.button_favorite);
        buttonDelete = findViewById(R.id.button_delete);
        buttonEdit = findViewById(R.id.button_edit);
        buttonBack = findViewById(R.id.button_back);
    }

    /**
     * Setup all button click listeners
     */
    private void setupButtonListeners() {
        buttonFavorite.setOnClickListener(v -> toggleFavorite());
        buttonDelete.setOnClickListener(v -> confirmDelete());
        buttonEdit.setOnClickListener(v -> editMemory());
        buttonBack.setOnClickListener(v -> finish());
    }

    /**
     * Load memory from database using ID
     * @param memoryId The database ID of the memory
     */
    private void loadMemory(int memoryId) {
        new Thread(() -> {
            currentMemory = database.memoryDao().getMemoryById(memoryId);
            runOnUiThread(() -> {
                if (currentMemory != null) {
                    displayMemory(currentMemory);
                } else {
                    Toast.makeText(DetailActivity.this, "Memory not found", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        }).start();
    }

    /**
     * Load memory data from intent extras passed from MemoryAdapter
     */
    private void loadMemoryFromIntentExtras() {
        String imageUri = getIntent().getStringExtra("memory_image_uri");
        String caption = getIntent().getStringExtra("memory_caption");
        String date = getIntent().getStringExtra("memory_date");
        boolean isFavorite = getIntent().getBooleanExtra("memory_is_favorite", false);
        int memoryId = getIntent().getIntExtra("memory_id", 0);

        // Create a Memory object from extras
        currentMemory = new Memory(imageUri, caption, date, isFavorite);
        currentMemory.setId(memoryId);
        displayMemory(currentMemory);
    }

    /**
     * Display memory details on the UI
     * @param memory The memory to display
     */
    private void displayMemory(Memory memory) {
        // Load and display image
        loadImageFromUri(memory.getImageUri());

        // Set caption
        if (memory.getCaption() != null && !memory.getCaption().isEmpty()) {
            textMemoryCaption.setText(memory.getCaption());
        } else {
            textMemoryCaption.setText("No caption");
        }

        // Set date
        if (memory.getDate() != null && !memory.getDate().isEmpty()) {
            textMemoryDate.setText(memory.getDate());
        } else {
            textMemoryDate.setText("No date");
        }

        // Update favorite button appearance
        updateFavoriteButton();
    }

    /**
     * Load and display image from URI
     * @param imageUriString The image URI as a string
     */
    private void loadImageFromUri(String imageUriString) {
        if (imageUriString != null && !imageUriString.isEmpty()) {
            try {
                Uri imageUri = Uri.parse(imageUriString);
                imageViewMemory.setImageURI(imageUri);
            } catch (Exception e) {
                imageViewMemory.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } else {
            imageViewMemory.setImageResource(android.R.drawable.ic_menu_gallery);
        }
    }

    /**
     * Toggle favorite status of the memory and update the database
     */
    private void toggleFavorite() {
        if (currentMemory == null) {
            Toast.makeText(this, "Cannot update favorite status", Toast.LENGTH_SHORT).show();
            return;
        }

        // Toggle favorite status
        boolean newFavoriteStatus = !currentMemory.isFavorite();
        currentMemory.setFavorite(newFavoriteStatus);

        // Update in database on background thread
        new Thread(() -> {
            try {
                // Update the favorite status in the database
                database.memoryDao().updateFavoriteStatus(currentMemory.getId(), newFavoriteStatus);

                runOnUiThread(() -> {
                    // Update UI
                    updateFavoriteButton();

                    // Show confirmation
                    String message = newFavoriteStatus
                        ? "Added to favorites"
                        : "Removed from favorites";
                    Toast.makeText(DetailActivity.this, message, Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                // Revert the change if database update fails
                currentMemory.setFavorite(!newFavoriteStatus);
                runOnUiThread(() -> {
                    Toast.makeText(
                            DetailActivity.this,
                            "Error updating favorite status: " + e.getMessage(),
                            Toast.LENGTH_SHORT
                    ).show();
                });
            }
        }).start();
    }

    /**
     * Update the favorite button appearance based on current favorite status
     */
    private void updateFavoriteButton() {
        if (currentMemory != null && currentMemory.isFavorite()) {
            // Heart filled icon for favorite
            buttonFavorite.setImageResource(android.R.drawable.ic_menu_edit);
            buttonFavorite.setContentDescription("Remove from favorites");
        } else {
            // Heart outline icon for non-favorite
            buttonFavorite.setImageResource(android.R.drawable.ic_menu_view);
            buttonFavorite.setContentDescription("Add to favorites");
        }
    }

    /**
     * Show confirmation dialog before deleting memory
     */
    private void confirmDelete() {
        if (currentMemory == null || currentMemory.getId() == 0) {
            Toast.makeText(this, "Cannot delete this memory", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete Memory")
                .setMessage("Are you sure you want to delete this memory? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> deleteMemory())
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Delete the current memory from the database
     */
    private void deleteMemory() {
        if (currentMemory != null && currentMemory.getId() != 0) {
            new Thread(() -> {
                try {
                    database.memoryDao().deleteMemory(currentMemory);
                    runOnUiThread(() -> {
                        Toast.makeText(
                                DetailActivity.this,
                                "Memory deleted successfully",
                                Toast.LENGTH_SHORT
                        ).show();
                        finish();
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> {
                        Toast.makeText(
                                DetailActivity.this,
                                "Error deleting memory: " + e.getMessage(),
                                Toast.LENGTH_SHORT
                        ).show();
                    });
                }
            }).start();
        }
    }

    /**
     * Edit memory functionality (placeholder for future implementation)
     */
    private void editMemory() {
        Toast.makeText(
                this,
                "Edit functionality will be implemented in the future",
                Toast.LENGTH_SHORT
        ).show();
    }
}
