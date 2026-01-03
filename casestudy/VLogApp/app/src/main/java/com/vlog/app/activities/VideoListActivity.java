package com.vlog.app.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.vlog.app.R;
import com.vlog.app.models.VLogVideo;
import com.vlog.app.utils.VideoManager;
import com.vlog.app.adapters.VideoGridAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * VideoListActivity - Display and manage all recorded V-Log videos
 * 
 * Features:
 * - Grid view of all recorded videos with thumbnails
 * - Video search and filtering capabilities
 * - Video playback integration
 * - Storage statistics display
 * - Video deletion and management
 */
public class VideoListActivity extends AppCompatActivity implements VideoGridAdapter.OnVideoClickListener {

    // UI Components
    private Toolbar toolbar;
    private EditText etSearch;
    private Button btnFilter;
    private TextView tvTotalVideos;
    private TextView tvTotalDuration;
    private TextView tvStorageUsed;
    private RecyclerView rvVideos;
    private LinearLayout layoutEmptyState;

    // Data components
    private VideoManager videoManager;
    private VideoGridAdapter videoAdapter;
    private List<VLogVideo> allVideos = new ArrayList<>();
    private List<VLogVideo> filteredVideos = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_list);

        initializeViews();
        setupToolbar();
        setupRecyclerView();
        setupSearchFunctionality();
        loadVideos();
    }

    /**
     * Initialize all UI views
     */
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        etSearch = findViewById(R.id.et_search);
        btnFilter = findViewById(R.id.btn_filter);
        tvTotalVideos = findViewById(R.id.tv_total_videos);
        tvTotalDuration = findViewById(R.id.tv_total_duration);
        tvStorageUsed = findViewById(R.id.tv_storage_used);
        rvVideos = findViewById(R.id.rv_videos);
        layoutEmptyState = findViewById(R.id.layout_empty_state);

        videoManager = new VideoManager(this);
    }

    /**
     * Setup toolbar with back navigation
     */
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    /**
     * Setup RecyclerView with grid layout
     */
    private void setupRecyclerView() {
        // Use GridLayoutManager for 2-column grid
        GridLayoutManager gridLayoutManager = new GridLayoutManager(this, 2);
        rvVideos.setLayoutManager(gridLayoutManager);

        // Initialize adapter
        videoAdapter = new VideoGridAdapter(filteredVideos, this);
        rvVideos.setAdapter(videoAdapter);
    }

    /**
     * Setup search functionality
     */
    private void setupSearchFunctionality() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterVideos(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnFilter.setOnClickListener(v -> showFilterOptions());
    }

    /**
     * Load all videos from storage
     */
    private void loadVideos() {
        allVideos = videoManager.getAllVideos();
        filteredVideos.clear();
        filteredVideos.addAll(allVideos);
        
        updateUI();
        updateStatistics();
    }

    /**
     * Filter videos based on search query
     */
    private void filterVideos(String query) {
        filteredVideos.clear();
        
        if (query.isEmpty()) {
            filteredVideos.addAll(allVideos);
        } else {
            String lowerCaseQuery = query.toLowerCase();
            for (VLogVideo video : allVideos) {
                if (video.getFileName().toLowerCase().contains(lowerCaseQuery) ||
                    (video.getTitle() != null && video.getTitle().toLowerCase().contains(lowerCaseQuery))) {
                    filteredVideos.add(video);
                }
            }
        }
        
        updateUI();
    }

    /**
     * Update UI based on video list
     */
    private void updateUI() {
        if (filteredVideos.isEmpty()) {
            rvVideos.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
        } else {
            rvVideos.setVisibility(View.VISIBLE);
            layoutEmptyState.setVisibility(View.GONE);
            videoAdapter.notifyDataSetChanged();
        }
    }

    /**
     * Update statistics display
     */
    private void updateStatistics() {
        int totalVideos = allVideos.size();
        long totalDuration = videoManager.getTotalDuration();
        long storageUsed = videoManager.getTotalStorageUsed();

        tvTotalVideos.setText(String.valueOf(totalVideos));
        tvTotalDuration.setText(formatDurationForStats(totalDuration));
        tvStorageUsed.setText(VideoManager.formatFileSize(storageUsed));
    }

    /**
     * Format duration for statistics display
     */
    private String formatDurationForStats(long durationMs) {
        long totalMinutes = durationMs / (1000 * 60);
        if (totalMinutes < 60) {
            return totalMinutes + "m";
        } else {
            long hours = totalMinutes / 60;
            long minutes = totalMinutes % 60;
            return hours + "h " + minutes + "m";
        }
    }

    /**
     * Show filter options (placeholder for advanced filtering)
     */
    private void showFilterOptions() {
        Toast.makeText(this, "Advanced filters coming soon!", Toast.LENGTH_SHORT).show();
        // TODO: Implement date range filtering, duration filtering, etc.
    }

    // VideoGridAdapter.OnVideoClickListener implementation

    @Override
    public void onVideoClick(VLogVideo video) {
        playVideo(video);
    }

    @Override
    public void onVideoLongClick(VLogVideo video) {
        showVideoOptions(video);
    }

    @Override
    public void onVideoInfo(VLogVideo video) {
        showVideoInfo(video);
    }

    /**
     * Play selected video using system video player
     */
    private void playVideo(VLogVideo video) {
        try {
            Intent playIntent = new Intent(Intent.ACTION_VIEW);
            Uri videoUri = Uri.parse("file://" + video.getFilePath());
            playIntent.setDataAndType(videoUri, "video/*");
            playIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            
            if (playIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(playIntent);
            } else {
                Toast.makeText(this, "No video player found", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error playing video: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Show video options (share, delete, rename, etc.)
     */
    private void showVideoOptions(VLogVideo video) {
        // Create options dialog
        String[] options = {"Play", "Share", "Delete", "Video Info", "Cancel"};
        
        androidx.appcompat.app.AlertDialog.Builder builder = 
            new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle(video.getFileName())
               .setItems(options, (dialog, which) -> {
                   switch (which) {
                       case 0: // Play
                           playVideo(video);
                           break;
                       case 1: // Share
                           shareVideo(video);
                           break;
                       case 2: // Delete
                           confirmDeleteVideo(video);
                           break;
                       case 3: // Video Info
                           showVideoInfo(video);
                           break;
                       case 4: // Cancel
                           dialog.dismiss();
                           break;
                   }
               })
               .show();
    }

    /**
     * Share video with other apps
     */
    private void shareVideo(VLogVideo video) {
        try {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            Uri videoUri = Uri.parse("file://" + video.getFilePath());
            shareIntent.setType("video/*");
            shareIntent.putExtra(Intent.EXTRA_STREAM, videoUri);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "My V-Log: " + video.getFileName());
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            
            startActivity(Intent.createChooser(shareIntent, "Share V-Log"));
        } catch (Exception e) {
            Toast.makeText(this, "Error sharing video: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Confirm video deletion
     */
    private void confirmDeleteVideo(VLogVideo video) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Delete V-Log")
            .setMessage("Are you sure you want to delete this V-Log?\n\n" + video.getFileName())
            .setPositiveButton("Delete", (dialog, which) -> deleteVideo(video))
            .setNegativeButton("Cancel", null)
            .show();
    }

    /**
     * Delete video from storage
     */
    private void deleteVideo(VLogVideo video) {
        if (videoManager.deleteVideo(video.getFilePath())) {
            allVideos.remove(video);
            filteredVideos.remove(video);
            updateUI();
            updateStatistics();
            Toast.makeText(this, "V-Log deleted successfully", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to delete V-Log", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Show detailed video information
     * Case Study: Display codec and technical information (3.4.1)
     */
    private void showVideoInfo(VLogVideo video) {
        StringBuilder info = new StringBuilder();
        info.append("File: ").append(video.getFileName()).append("\n\n");
        info.append("Duration: ").append(video.getFormattedDuration()).append("\n");
        info.append("Resolution: ").append(video.getResolution()).append("\n");
        info.append("File Size: ").append(video.getFormattedFileSize()).append("\n");
        info.append("Bitrate: ").append(video.getBitrate()).append(" bps\n\n");
        
        // Case Study: Show codec information for educational purposes
        String codecInfo = videoManager.getVideoCodecInfo(video.getFilePath());
        info.append("Technical Details:\n").append(codecInfo);

        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("V-Log Information")
            .setMessage(info.toString())
            .setPositiveButton("OK", null)
            .setNeutralButton("Play", (dialog, which) -> playVideo(video))
            .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh video list in case new videos were added
        loadVideos();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}