package com.example.timecapsule.adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.timecapsule.R;
import com.example.timecapsule.activity.DetailActivity;
import com.example.timecapsule.database.MemoryDatabase;
import com.example.timecapsule.model.Memory;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView Adapter for displaying memories in a list.
 * Each item shows a thumbnail image, caption, and date with favorite toggle button.
 * Click listeners handle navigation to DetailActivity and favorite status updates.
 */
public class MemoryAdapter extends RecyclerView.Adapter<MemoryAdapter.MemoryViewHolder> {

    private List<Memory> memories;
    private Context context;
    private SimpleDateFormat dateFormat;
    private MemoryDatabase database;

    /**
     * Constructor for MemoryAdapter
     *
     * @param context  Application context
     * @param memories List of memories to display
     */
    public MemoryAdapter(Context context, List<Memory> memories) {
        this.context = context;
        this.memories = memories != null ? memories : new ArrayList<>();
        this.dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        this.database = MemoryDatabase.getInstance(context);
    }

    @NonNull
    @Override
    public MemoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_memory, parent, false);
        return new MemoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MemoryViewHolder holder, int position) {
        Memory memory = memories.get(position);
        holder.bind(memory);
    }

    @Override
    public int getItemCount() {
        return memories.size();
    }

    /**
     * Update the list of memories and refresh the UI
     *
     * @param newMemories Updated list of memories
     */
    public void updateList(List<Memory> newMemories) {
        this.memories = newMemories;
        notifyDataSetChanged();
    }

    /**
     * Inner ViewHolder class for memory list items
     */
    public class MemoryViewHolder extends RecyclerView.ViewHolder {

        private ImageView imageViewThumbnail;
        private TextView textViewCaption;
        private TextView textViewDate;
        private ImageButton buttonFavoriteItem;

        /**
         * Constructor for MemoryViewHolder
         *
         * @param itemView The view for the list item
         */
        public MemoryViewHolder(@NonNull View itemView) {
            super(itemView);

            // Initialize UI components
            imageViewThumbnail = itemView.findViewById(R.id.memory_image);
            textViewCaption = itemView.findViewById(R.id.memory_caption);
            textViewDate = itemView.findViewById(R.id.memory_date);
            buttonFavoriteItem = itemView.findViewById(R.id.button_favorite_item);

            // Set click listener on the entire item (open detail view)
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    Memory memory = memories.get(position);
                    openDetailActivity(memory);
                }
            });

            // Set click listener on favorite button (toggle favorite)
            buttonFavoriteItem.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    Memory memory = memories.get(position);
                    toggleFavoriteInList(memory, position);
                }
            });
        }

        /**
         * Bind memory data to the view holder
         *
         * @param memory The memory object to display
         */
        public void bind(Memory memory) {
            // Load and display image from URI
            loadImageFromUri(memory.getImageUri());

            // Set caption text
            if (memory.getCaption() != null && !memory.getCaption().isEmpty()) {
                textViewCaption.setText(memory.getCaption());
            } else {
                textViewCaption.setText("No caption");
            }

            // Set date text
            if (memory.getDate() != null && !memory.getDate().isEmpty()) {
                textViewDate.setText(memory.getDate());
            } else {
                textViewDate.setText("No date");
            }

            // Update favorite button appearance
            updateFavoriteButtonAppearance(memory);
        }

        /**
         * Load and display image from the stored URI
         *
         * @param imageUriString The image URI as a string
         */
        private void loadImageFromUri(String imageUriString) {
            if (imageUriString != null && !imageUriString.isEmpty()) {
                try {
                    // Convert string URI back to Uri object
                    Uri imageUri = Uri.parse(imageUriString);
                    // Load image into ImageView
                    imageViewThumbnail.setImageURI(imageUri);
                } catch (Exception e) {
                    // If image loading fails, show placeholder
                    imageViewThumbnail.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            } else {
                // If no URI provided, show placeholder
                imageViewThumbnail.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        }

        /**
         * Update favorite button appearance based on current favorite status
         *
         * @param memory The memory object
         */
        private void updateFavoriteButtonAppearance(Memory memory) {
            if (memory.isFavorite()) {
                buttonFavoriteItem.setImageResource(android.R.drawable.ic_menu_edit);
                buttonFavoriteItem.setContentDescription("Remove from favorites");
            } else {
                buttonFavoriteItem.setImageResource(android.R.drawable.ic_menu_view);
                buttonFavoriteItem.setContentDescription("Add to favorites");
            }
        }

        /**
         * Toggle favorite status and update in database
         *
         * @param memory The memory to toggle
         * @param position The position in the list
         */
        private void toggleFavoriteInList(Memory memory, int position) {
            // Toggle favorite status
            boolean newFavoriteStatus = !memory.isFavorite();
            memory.setFavorite(newFavoriteStatus);

            // Update appearance immediately
            updateFavoriteButtonAppearance(memory);

            // Update in database on background thread
            new Thread(() -> {
                try {
                    database.memoryDao().updateFavoriteStatus(memory.getId(), newFavoriteStatus);
                } catch (Exception e) {
                    // Revert on error
                    memory.setFavorite(!newFavoriteStatus);
                    if (context instanceof androidx.appcompat.app.AppCompatActivity) {
                        ((androidx.appcompat.app.AppCompatActivity) context).runOnUiThread(() -> {
                            Toast.makeText(
                                    context,
                                    "Error updating favorite: " + e.getMessage(),
                                    Toast.LENGTH_SHORT
                            ).show();
                            updateFavoriteButtonAppearance(memory);
                        });
                    }
                }
            }).start();
        }

        /**
         * Open DetailActivity and pass memory data
         *
         * @param memory The memory to display details for
         */
        private void openDetailActivity(Memory memory) {
            Intent intent = new Intent(context, DetailActivity.class);

            // Pass memory ID
            intent.putExtra("memory_id", memory.getId());

            // Pass complete memory data
            intent.putExtra("memory_image_uri", memory.getImageUri());
            intent.putExtra("memory_caption", memory.getCaption());
            intent.putExtra("memory_date", memory.getDate());
            intent.putExtra("memory_is_favorite", memory.isFavorite());

            // Start the activity
            context.startActivity(intent);
        }
    }
}
