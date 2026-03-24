package com.example.timecapsule.activity;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.timecapsule.R;
import com.example.timecapsule.database.MemoryDatabase;
import com.example.timecapsule.model.Memory;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Activity to create a new memory with image, caption, and date.
 * Users can select an image from the gallery, add a caption, pick a date, and save.
 * Handles runtime permissions for accessing device storage (Android 13+ and below).
 */
public class AddMemoryActivity extends AppCompatActivity {

    // UI Components
    private ImageView imagePreview;
    private TextView textImagePath;
    private Button buttonSelectImage;
    private EditText editCaption;
    private TextView textSelectedDate;
    private Button buttonPickDate;
    private Button buttonSave;
    private Button buttonCancel;

    // Data
    private Uri selectedImageUri;
    private String selectedDate;
    private MemoryDatabase database;
    private SimpleDateFormat dateFormat;
    private Calendar calendar;

    // Activity Result Launcher for image selection
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_memory);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize database
        database = MemoryDatabase.getInstance(this);

        // Initialize date format and calendar
        dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        calendar = Calendar.getInstance();

        // Initialize UI components
        initializeUI();

        // Setup image picker launcher
        setupImagePickerLauncher();

        // Setup button listeners
        setupButtonListeners();
    }

    /**
     * Initialize all UI components from layout
     */
    private void initializeUI() {
        imagePreview = findViewById(R.id.image_preview);
        textImagePath = findViewById(R.id.text_image_path);
        buttonSelectImage = findViewById(R.id.button_select_image);
        editCaption = findViewById(R.id.edit_caption);
        textSelectedDate = findViewById(R.id.text_selected_date);
        buttonPickDate = findViewById(R.id.button_pick_date);
        buttonSave = findViewById(R.id.button_save);
        buttonCancel = findViewById(R.id.button_cancel);
    }

    /**
     * Setup the image picker launcher to handle gallery image selection
     */
    private void setupImagePickerLauncher() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        selectedImageUri = data.getData();
                        if (selectedImageUri != null) {
                            persistImageReadPermission(data, selectedImageUri);
                            displaySelectedImage(selectedImageUri);
                        }
                    }
                }
        );
    }

    /**
     * Display the selected image in the ImageView
     * @param imageUri The URI of the selected image
     */
    private void displaySelectedImage(Uri imageUri) {
        imagePreview.setImageURI(imageUri);
        textImagePath.setText(getString(R.string.image_path_label, imageUri.getLastPathSegment()));
    }

    /**
     * Persist long-term URI read permission so images remain available after app restarts.
     */
    private void persistImageReadPermission(Intent data, Uri imageUri) {
        int takeFlags = data.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION;
        if (takeFlags == 0) {
            takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION;
        }
        try {
            getContentResolver().takePersistableUriPermission(imageUri, takeFlags);
        } catch (SecurityException ignored) {
            // Some providers do not support persistable grants; best effort only.
        }
    }

    /**
     * Setup all button click listeners
     */
    private void setupButtonListeners() {
        buttonSelectImage.setOnClickListener(v -> checkAndOpenGallery());
        buttonPickDate.setOnClickListener(v -> showDatePickerDialog());
        buttonSave.setOnClickListener(v -> saveMemory());
        buttonCancel.setOnClickListener(v -> finish());
    }

    /**
     * Check if permission is granted, request if necessary, then open gallery
     */
    private void checkAndOpenGallery() {
        // ACTION_OPEN_DOCUMENT gives scoped access and does not require broad storage permission.
        openImageGallery();
    }

    /**
     * Open the gallery to select an image using ACTION_OPEN_DOCUMENT.
     */
    private void openImageGallery() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        imagePickerLauncher.launch(intent);
    }

    /**
     * Show a date picker dialog for selecting the memory date
     */
    private void showDatePickerDialog() {
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                AddMemoryActivity.this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    // Update calendar with selected date
                    calendar.set(selectedYear, selectedMonth, selectedDay);
                    selectedDate = dateFormat.format(calendar.getTime());
                    textSelectedDate.setText(selectedDate);
                },
                year, month, day
        );

        datePickerDialog.show();
    }

    /**
     * Save the memory to the database with image URI, caption, and date
     */
    private void saveMemory() {
        // Validate all required fields
        if (selectedImageUri == null) {
            Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show();
            return;
        }

        String caption = editCaption.getText().toString().trim();
        if (caption.isEmpty()) {
            Toast.makeText(this, "Please enter a caption", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedDate == null || selectedDate.isEmpty()) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create Memory object with selected data
        Memory memory = new Memory(
                selectedImageUri.toString(),
                caption,
                selectedDate,
                false  // Not favorite by default
        );

        // Save to database on background thread
        new Thread(() -> {
            try {
                database.memoryDao().insertMemory(memory);
                runOnUiThread(() -> {
                    Toast.makeText(
                            AddMemoryActivity.this,
                            "Memory saved successfully!",
                            Toast.LENGTH_SHORT
                    ).show();
                    finish();  // Return to previous activity
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(
                            AddMemoryActivity.this,
                            "Error saving memory: " + e.getMessage(),
                            Toast.LENGTH_SHORT
                    ).show();
                });
            }
        }).start();
    }
}
