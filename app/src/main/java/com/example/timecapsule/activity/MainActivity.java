package com.example.timecapsule.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.timecapsule.R;
import com.example.timecapsule.adapter.MemoryAdapter;
import com.example.timecapsule.database.MemoryDatabase;
import com.example.timecapsule.model.Memory;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/**
 * MainActivity displays a timeline of all memories from the Room Database.
 * Uses a RecyclerView with MemoryAdapter to show memories in chronological order (latest first).
 * Includes a FAB button to create new memories.
 */
public class MainActivity extends AppCompatActivity {

    // UI Components
    private RecyclerView recyclerView;
    private MemoryAdapter adapter;
    private TextView emptyStateText;
    private FloatingActionButton fabAddMemory;

    // Database
    private MemoryDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize database
        database = MemoryDatabase.getInstance(this);

        // Initialize UI components
        initializeUI();

        // Setup RecyclerView with adapter
        setupRecyclerView();

        // Setup FAB button
        setupFAB();

        // Load memories from database
        loadMemories();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload memories when returning to this activity (e.g., after adding/deleting)
        loadMemories();
    }

    /**
     * Initialize UI components from layout
     */
    private void initializeUI() {
        recyclerView = findViewById(R.id.memories_recycler_view);
        emptyStateText = findViewById(R.id.empty_state_text);
        fabAddMemory = findViewById(R.id.fab_add_memory);
    }

    /**
     * Setup RecyclerView with MemoryAdapter and LinearLayoutManager
     */
    private void setupRecyclerView() {
        // Create and set layout manager
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);

        // Create adapter with empty list (will be populated when data loads)
        adapter = new MemoryAdapter(this, new ArrayList<>());
        recyclerView.setAdapter(adapter);
    }

    /**
     * Setup floating action button to open AddMemoryActivity
     */
    private void setupFAB() {
        fabAddMemory.setOnClickListener(v -> openAddMemoryActivity());
    }

    /**
     * Open AddMemoryActivity to create a new memory
     */
    private void openAddMemoryActivity() {
        Intent intent = new Intent(MainActivity.this, AddMemoryActivity.class);
        startActivity(intent);
    }

    /**
     * Load memories from Room Database on background thread
     * Fetches memories sorted by date (latest first)
     */
    private void loadMemories() {
        new Thread(() -> {
            try {
                // Fetch all memories sorted by date (newest first)
                List<Memory> memories = database.memoryDao().getAllMemoriesSortedByDate();

                // Update UI on main thread
                runOnUiThread(() -> {
                    displayMemories(memories);
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    emptyStateText.setText("Error loading memories");
                    emptyStateText.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                });
            }
        }).start();
    }

    /**
     * Display memories in the RecyclerView or show empty state message
     * @param memories List of memories to display (should be sorted by date, latest first)
     */
    private void displayMemories(List<Memory> memories) {
        if (memories == null || memories.isEmpty()) {
            // Show empty state message
            recyclerView.setVisibility(View.GONE);
            emptyStateText.setVisibility(View.VISIBLE);
            emptyStateText.setText(R.string.no_memories);
        } else {
            // Show memories in RecyclerView
            recyclerView.setVisibility(View.VISIBLE);
            emptyStateText.setVisibility(View.GONE);

            // Update adapter with memories
            adapter.updateList(memories);
        }
    }
}
