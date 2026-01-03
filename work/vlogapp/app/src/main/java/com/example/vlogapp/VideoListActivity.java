package com.example.vlogapp;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.List;

/**
 * VideoListActivity - Displays list of recorded V-Logs
 * 
 * Features:
 * - RecyclerView with custom adapter for video list
 * - Play, share, and delete video functionality
 * - Storage usage information
 * - Empty state handling
 * - Sorting options
 */
public class VideoListActivity extends AppCompatActivity {

    private static final String TAG = "VideoListActivity";
    
    // UI Components
    private RecyclerView recyclerVideoList;
    private LinearLayout layoutEmptyState;
    private TextView tvVideoCount;
    private TextView tvStorageInfo;
    private Button btnBack;
    private Button btnSort;
    private Button btnClearAll;
    private Button btnRefresh;
    private Button btnRecordFirstVlog;
    
    // Data and Adapter
    private VideoAdapter videoAdapter;
    private List<File> videoFiles;
    
    // Sort state
    private boolean sortByDateDesc = true; // true = newest first, false = oldest first
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_list);
        
        initializeViews();
        setupRecyclerView();
        setupClickListeners();
        loadVideoList();
    }
    
    /**
     * Initialize all UI components
     */
    private void initializeViews() {
        recyclerVideoList = findViewById(R.id.recycler_video_list);
        layoutEmptyState = findViewById(R.id.layout_empty_state);
        tvVideoCount = findViewById(R.id.tv_video_count);
        tvStorageInfo = findViewById(R.id.tv_storage_info);
        btnBack = findViewById(R.id.btn_back);
        btnSort = findViewById(R.id.btn_sort);
        btnClearAll = findViewById(R.id.btn_clear_all);
        btnRefresh = findViewById(R.id.btn_refresh);
        btnRecordFirstVlog = findViewById(R.id.btn_record_first_vlog);
    }
    
    /**
     * Setup RecyclerView with adapter and layout manager
     */
    private void setupRecyclerView() {
        recyclerVideoList.setLayoutManager(new LinearLayoutManager(this));
        
        // Initialize adapter with click listeners
        videoAdapter = new VideoAdapter(new VideoAdapter.VideoClickListener() {
            @Override
            public void onPlayClick(File videoFile) {
                playVideo(videoFile);
            }
            
            @Override
            public void onShareClick(File videoFile) {
                shareVideo(videoFile);
            }
            
            @Override
            public void onDeleteClick(File videoFile) {
                confirmDeleteVideo(videoFile);
            }
        });
        
        recyclerVideoList.setAdapter(videoAdapter);
    }
    
    /**
     * Setup click listeners for all buttons
     */
    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());
        
        btnSort.setOnClickListener(v -> toggleSort());
        
        btnClearAll.setOnClickListener(v -> confirmClearAll());
        
        btnRefresh.setOnClickListener(v -> {
            loadVideoList();
            Toast.makeText(this, "Video list refreshed", Toast.LENGTH_SHORT).show();
        });
        
        btnRecordFirstVlog.setOnClickListener(v -> {
            // Return to main activity
            finish();
        });
    }
    
    /**
     * Load and display video list
     */
    private void loadVideoList() {
        videoFiles = VideoUtils.getAllVlogFiles(this);
        
        if (videoFiles.isEmpty()) {
            showEmptyState();
        } else {
            showVideoList();
        }
        
        updateUI();
    }
    
    /**
     * Show empty state when no videos exist
     */
    private void showEmptyState() {
        recyclerVideoList.setVisibility(View.GONE);
        layoutEmptyState.setVisibility(View.VISIBLE);
    }
    
    /**
     * Show video list with RecyclerView
     */
    private void showVideoList() {
        layoutEmptyState.setVisibility(View.GONE);
        recyclerVideoList.setVisibility(View.VISIBLE);
        
        videoAdapter.updateVideoList(videoFiles);
    }
    
    /**
     * Update UI elements (counts, storage info)
     */
    private void updateUI() {
        // Update video count
        int videoCount = videoFiles.size();
        if (videoCount == 0) {
            tvVideoCount.setText("No V-Logs recorded yet");
        } else if (videoCount == 1) {
            tvVideoCount.setText("1 V-Log recorded");
        } else {
            tvVideoCount.setText(videoCount + " V-Logs recorded");
        }
        
        // Update storage info
        double totalStorageMB = VideoUtils.getTotalStorageUsedMB(this);
        if (totalStorageMB < 1.0) {
            tvStorageInfo.setText(String.format("%.1f KB", totalStorageMB * 1024));
        } else {
            tvStorageInfo.setText(String.format("%.1f MB", totalStorageMB));
        }
        
        // Update sort button text
        btnSort.setText(sortByDateDesc ? "🔀 Newest First" : "🔀 Oldest First");
    }
    
    /**
     * Toggle sort order between newest/oldest first
     */
    private void toggleSort() {
        sortByDateDesc = !sortByDateDesc;
        loadVideoList(); // Reload with new sort order
        
        String message = sortByDateDesc ? "Sorted by newest first" : "Sorted by oldest first";
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Play selected video
     */
    private void playVideo(File videoFile) {
        try {
            Intent playIntent = new Intent(Intent.ACTION_VIEW);
            Uri videoUri = Uri.fromFile(videoFile);
            playIntent.setDataAndType(videoUri, "video/mp4");
            playIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            
            // Check if there's an app that can handle video playback
            if (playIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(playIntent);
            } else {
                Toast.makeText(this, "No video player app found", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error playing video: " + e.getMessage(), 
                Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Share selected video
     */
    private void shareVideo(File videoFile) {
        try {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            Uri videoUri = Uri.fromFile(videoFile);
            shareIntent.setType("video/mp4");
            shareIntent.putExtra(Intent.EXTRA_STREAM, videoUri);
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Check out my V-Log!");
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            
            Intent chooser = Intent.createChooser(shareIntent, "Share V-Log");
            if (shareIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(chooser);
            } else {
                Toast.makeText(this, "No sharing apps available", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error sharing video: " + e.getMessage(), 
                Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Show confirmation dialog before deleting video
     */
    private void confirmDeleteVideo(File videoFile) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete V-Log")
               .setMessage("Are you sure you want to delete this V-Log? This action cannot be undone.")
               .setIcon(android.R.drawable.ic_dialog_alert)
               .setPositiveButton("Delete", (dialog, which) -> deleteVideo(videoFile))
               .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
               .show();
    }
    
    /**
     * Delete selected video file
     */
    private void deleteVideo(File videoFile) {
        if (VideoUtils.deleteVideo(videoFile)) {
            Toast.makeText(this, "V-Log deleted successfully", Toast.LENGTH_SHORT).show();
            loadVideoList(); // Refresh the list
        } else {
            Toast.makeText(this, "Failed to delete V-Log", Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Show confirmation dialog before clearing all videos
     */
    private void confirmClearAll() {
        if (videoFiles.isEmpty()) {
            Toast.makeText(this, "No V-Logs to clear", Toast.LENGTH_SHORT).show();
            return;
        }
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Clear All V-Logs")
               .setMessage("Are you sure you want to delete ALL " + videoFiles.size() + 
                          " V-Logs? This action cannot be undone.")
               .setIcon(android.R.drawable.ic_dialog_alert)
               .setPositiveButton("Delete All", (dialog, which) -> clearAllVideos())
               .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
               .show();
    }
    
    /**
     * Delete all video files
     */
    private void clearAllVideos() {
        int deletedCount = 0;
        
        for (File videoFile : videoFiles) {
            if (VideoUtils.deleteVideo(videoFile)) {
                deletedCount++;
            }
        }
        
        if (deletedCount > 0) {
            Toast.makeText(this, deletedCount + " V-Logs deleted successfully", 
                Toast.LENGTH_SHORT).show();
            loadVideoList(); // Refresh the list
        } else {
            Toast.makeText(this, "Failed to delete V-Logs", Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Handle activity result (for video playback return)
     */
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh the list when returning to this activity
        loadVideoList();
    }
}