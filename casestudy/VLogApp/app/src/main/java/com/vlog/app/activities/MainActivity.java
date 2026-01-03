package com.vlog.app.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.VideoView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.MediaController;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.vlog.app.R;
import com.vlog.app.utils.VideoManager;

import java.io.File;

/**
 * Main Activity for V-Log Application
 * 
 * This activity demonstrates the implementation of multimedia components as per:
 * - 3.4.1: Media Container & Codecs Analysis (MP4 + H.264 + AAC)
 * - 3.4.2: Media Playback, Capture, & Storage (Built-in vs In-app)
 * 
 * Case Study Focus: Built-in Camera Implementation vs Custom Camera Control
 */
public class MainActivity extends AppCompatActivity {

    // Request codes for different intents
    private static final int VIDEO_CAPTURE_REQUEST_CODE = 1001;
    private static final int CUSTOM_CAMERA_REQUEST_CODE = 1002;
    private static final int PERMISSION_REQUEST_CODE = 1003;

    // UI Components
    private Button btnCaptureBuiltin;
    private Button btnCaptureCustom;
    private Button btnViewAllVideos;
    private Button btnPlayLatest;
    private VideoView videoPlayer;
    private TextView tvStatus;

    // Utility classes
    private VideoManager videoManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize components
        initializeViews();
        initializeVideoManager();
        setupClickListeners();

        // Check and request permissions
        checkPermissions();

        // Update UI with current video stats
        updateVideoStats();
    }

    /**
     * Initialize all UI views
     */
    private void initializeViews() {
        btnCaptureBuiltin = findViewById(R.id.btn_capture_builtin);
        btnCaptureCustom = findViewById(R.id.btn_capture_custom);
        btnViewAllVideos = findViewById(R.id.btn_view_all_videos);
        btnPlayLatest = findViewById(R.id.btn_play_latest);
        videoPlayer = findViewById(R.id.video_player);
        tvStatus = findViewById(R.id.tv_status);

        // Setup video player with media controls
        MediaController mediaController = new MediaController(this);
        videoPlayer.setMediaController(mediaController);
        mediaController.setAnchorView(videoPlayer);
    }

    /**
     * Initialize video management utility
     */
    private void initializeVideoManager() {
        videoManager = new VideoManager(this);
    }

    /**
     * Setup click listeners for all buttons
     */
    private void setupClickListeners() {
        // Built-in Camera Recording (3.4.2a - Built-in Mechanism)
        btnCaptureBuiltin.setOnClickListener(v -> startBuiltinCameraCapture());

        // Custom Camera Recording (3.4.2b - In-app Mechanism)
        btnCaptureCustom.setOnClickListener(v -> startCustomCameraCapture());

        // View all recorded videos
        btnViewAllVideos.setOnClickListener(v -> openVideoListActivity());

        // Play latest recorded video
        btnPlayLatest.setOnClickListener(v -> playLatestVideo());
    }

    /**
     * Case Study Implementation: Built-in Camera Capture (3.4.2a)
     * 
     * Advantages:
     * - Simple implementation (3 lines of code)
     * - Automatic codec selection (H.264/AAC in MP4)
     * - Built-in UI controls and error handling
     * - Guaranteed compatibility across Android devices
     * 
     * Disadvantages:
     * - Limited control over video quality/format
     * - User leaves the app (UX interruption)
     * - Cannot customize recording UI
     */
    private void startBuiltinCameraCapture() {
        try {
            // Step 1: Create the video capture intent
            Intent videoIntent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
            
            // Optional: Set video quality (HIGH = 1, LOW = 0)
            videoIntent.putExtra(MediaStore.EXTRA_VIDEO_QUALITY, 1);
            
            // Optional: Set maximum duration (in seconds)
            videoIntent.putExtra(MediaStore.EXTRA_DURATION_LIMIT, 60);
            
            // Step 2: Start the camera activity expecting a result
            if (videoIntent.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(videoIntent, VIDEO_CAPTURE_REQUEST_CODE);
                updateStatus("Opening built-in camera...");
            } else {
                Toast.makeText(this, "No camera app available", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error starting camera: " + e.getMessage(), 
                         Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Case Study Implementation: Custom Camera Capture (3.4.2b)
     * 
     * Advantages:
     * - Full control over video format/quality settings
     * - Custom UI design within the app
     * - Can set specific H.264 profiles and bitrates
     * - Enhanced user experience (no app switching)
     * 
     * Disadvantages:
     * - Complex implementation (CameraX/Camera2 APIs)
     * - Must handle camera lifecycle and permissions
     * - Potential compatibility issues across devices
     * - Larger APK size due to camera dependencies
     */
    private void startCustomCameraCapture() {
        Intent customCameraIntent = new Intent(this, CustomCameraActivity.class);
        startActivityForResult(customCameraIntent, CUSTOM_CAMERA_REQUEST_CODE);
        updateStatus("Opening custom camera...");
    }

    /**
     * Handle results from camera activities
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            switch (requestCode) {
                case VIDEO_CAPTURE_REQUEST_CODE:
                    handleBuiltinCameraResult(data);
                    break;
                    
                case CUSTOM_CAMERA_REQUEST_CODE:
                    handleCustomCameraResult(data);
                    break;
            }
        } else {
            updateStatus("Recording cancelled");
        }
    }

    /**
     * Process video captured using built-in camera
     */
    private void handleBuiltinCameraResult(Intent data) {
        if (data != null && data.getData() != null) {
            Uri videoUri = data.getData();
            
            // Save video to app's directory and get local path
            String localPath = videoManager.saveVideoFromUri(videoUri);
            
            if (localPath != null) {
                // Play the recorded video
                playVideo(localPath);
                updateStatus("Video recorded successfully!");
                updateVideoStats();
            } else {
                updateStatus("Error saving video");
            }
        }
    }

    /**
     * Process video captured using custom camera
     */
    private void handleCustomCameraResult(Intent data) {
        if (data != null) {
            String videoPath = data.getStringExtra("video_path");
            if (videoPath != null) {
                playVideo(videoPath);
                updateStatus("Custom video recorded successfully!");
                updateVideoStats();
            }
        }
    }

    /**
     * Play video in the VideoView
     */
    private void playVideo(String videoPath) {
        try {
            Uri videoUri = Uri.fromFile(new File(videoPath));
            videoPlayer.setVideoURI(videoUri);
            videoPlayer.start();
        } catch (Exception e) {
            Toast.makeText(this, "Error playing video: " + e.getMessage(), 
                         Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Play the latest recorded video
     */
    private void playLatestVideo() {
        String latestVideoPath = videoManager.getLatestVideoPath();
        if (latestVideoPath != null) {
            playVideo(latestVideoPath);
            updateStatus("Playing latest V-Log");
        } else {
            Toast.makeText(this, "No videos found", Toast.LENGTH_SHORT).show();
            updateStatus("No V-Logs recorded yet");
        }
    }

    /**
     * Open video list activity
     */
    private void openVideoListActivity() {
        Intent intent = new Intent(this, VideoListActivity.class);
        startActivity(intent);
    }

    /**
     * Update status text
     */
    private void updateStatus(String message) {
        tvStatus.setText(message);
    }

    /**
     * Update video statistics display
     */
    private void updateVideoStats() {
        int videoCount = videoManager.getVideoCount();
        if (videoCount > 0) {
            updateStatus(String.format("You have %d V-Log%s recorded", 
                                     videoCount, videoCount == 1 ? "" : "s"));
        } else {
            updateStatus("Ready to record your first V-Log!");
        }
    }

    /**
     * Check and request necessary permissions
     */
    private void checkPermissions() {
        String[] permissions = {
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE
        };

        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) 
                != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, permissions, PERMISSION_REQUEST_CODE);
                return;
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
                                         @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allPermissionsGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allPermissionsGranted = false;
                    break;
                }
            }
            
            if (!allPermissionsGranted) {
                Toast.makeText(this, "Camera and storage permissions are required", 
                             Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateVideoStats();
    }
}