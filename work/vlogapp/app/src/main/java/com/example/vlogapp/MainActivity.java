package com.example.vlogapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * MainActivity for V-Log Video Diary App
 * 
 * Features implemented according to Case Study requirements:
 * - Built-in Camera functionality (3.4.2a) using Intent
 * - Video playback with MediaPlayer controls
 * - MP4/H.264 format for universal compatibility (3.4.1)
 * - Navigation to custom camera and video history
 */
public class MainActivity extends AppCompatActivity {

    // Constants
    private static final int CAMERA_PERMISSION_REQUEST_CODE = 100;
    private static final int AUDIO_PERMISSION_REQUEST_CODE = 101;
    
    // UI Components
    private Button btnCaptureBuiltin;
    private Button btnCaptureCustom;
    private Button btnViewVlogs;
    private Button btnPlay;
    private Button btnPause;
    private VideoView videoPlayer;
    private TextView tvStatus;
    
    // Current video URI
    private Uri currentVideoUri;
    
    // Activity Result Launcher for Built-in Camera
    private ActivityResultLauncher<Intent> builtinCameraLauncher;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initializeViews();
        setupVideoPlayer();
        setupActivityResultLaunchers();
        setupClickListeners();
        checkPermissions();
        
        // Load latest video if available
        loadLatestVideo();
    }
    
    /**
     * Initialize all UI components
     */
    private void initializeViews() {
        btnCaptureBuiltin = findViewById(R.id.btn_capture_builtin);
        btnCaptureCustom = findViewById(R.id.btn_capture_custom);
        btnViewVlogs = findViewById(R.id.btn_view_vlogs);
        btnPlay = findViewById(R.id.btn_play);
        btnPause = findViewById(R.id.btn_pause);
        videoPlayer = findViewById(R.id.video_player);
        tvStatus = findViewById(R.id.tv_status);
    }
    
    /**
     * Setup VideoView with media controls
     */
    private void setupVideoPlayer() {
        MediaController mediaController = new MediaController(this);
        videoPlayer.setMediaController(mediaController);
        mediaController.setAnchorView(videoPlayer);
    }
    
    /**
     * Setup Activity Result Launchers for camera operations
     */
    private void setupActivityResultLaunchers() {
        // Built-in Camera Result Launcher
        builtinCameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        handleBuiltinCameraResult(result.getData());
                    } else {
                        updateStatus("Recording cancelled");
                    }
                }
            }
        );
    }
    
    /**
     * Setup click listeners for all buttons
     */
    private void setupClickListeners() {
        // Built-in Camera Button
        btnCaptureBuiltin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startBuiltinCamera();
            }
        });
        
        // Custom Camera Button
        btnCaptureCustom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startCustomCamera();
            }
        });
        
        // View V-Logs History Button
        btnViewVlogs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openVideoHistory();
            }
        });
        
        // Play Button
        btnPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                playVideo();
            }
        });
        
        // Pause Button
        btnPause.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pauseVideo();
            }
        });
    }
    
    /**
     * Check and request necessary permissions
     */
    private void checkPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.CAMERA},
                CAMERA_PERMISSION_REQUEST_CODE);
        }
        
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.RECORD_AUDIO},
                AUDIO_PERMISSION_REQUEST_CODE);
        }
    }
    
    /**
     * Start Built-in Camera for video recording
     * Implementation of 3.4.2a - Built-in Mechanism using Intent
     */
    private void startBuiltinCamera() {
        if (!hasRequiredPermissions()) {
            Toast.makeText(this, "Camera and audio permissions required", 
                Toast.LENGTH_SHORT).show();
            return;
        }
        
        try {
            // Create Intent for video capture
            Intent videoIntent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
            
            // Optional: Set video quality (HIGH = 1, LOW = 0)
            videoIntent.putExtra(MediaStore.EXTRA_VIDEO_QUALITY, 1);
            
            // Optional: Set maximum duration (in seconds)
            videoIntent.putExtra(MediaStore.EXTRA_DURATION_LIMIT, 60);
            
            // Check if camera app is available
            if (videoIntent.resolveActivity(getPackageManager()) != null) {
                updateStatus("Opening built-in camera...");
                builtinCameraLauncher.launch(videoIntent);
            } else {
                Toast.makeText(this, "No camera app available", 
                    Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error starting camera: " + e.getMessage(), 
                Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Handle result from built-in camera
     */
    private void handleBuiltinCameraResult(Intent data) {
        try {
            // Get the video URI from the result
            Uri videoUri = data.getData();
            
            if (videoUri != null) {
                currentVideoUri = videoUri;
                
                // Copy video to app's private storage for consistent access
                Uri savedUri = VideoUtils.saveVideoToAppStorage(this, videoUri);
                if (savedUri != null) {
                    currentVideoUri = savedUri;
                    
                    // Setup video player with the new video
                    setupVideoForPlayback(currentVideoUri);
                    updateStatus("V-Log recorded successfully!");
                    
                    Toast.makeText(this, "Video saved to V-Log collection", 
                        Toast.LENGTH_SHORT).show();
                } else {
                    updateStatus("Error saving video");
                }
            } else {
                updateStatus("No video data received");
            }
        } catch (Exception e) {
            updateStatus("Error processing video: " + e.getMessage());
        }
    }
    
    /**
     * Start Custom Camera Activity
     */
    private void startCustomCamera() {
        if (!hasRequiredPermissions()) {
            Toast.makeText(this, "Camera and audio permissions required", 
                Toast.LENGTH_SHORT).show();
            return;
        }
        
        Intent intent = new Intent(this, CameraActivity.class);
        startActivity(intent);
    }
    
    /**
     * Open Video History Activity
     */
    private void openVideoHistory() {
        Intent intent = new Intent(this, VideoListActivity.class);
        startActivity(intent);
    }
    
    /**
     * Setup video player for playback
     */
    private void setupVideoForPlayback(Uri videoUri) {
        try {
            videoPlayer.setVideoURI(videoUri);
            videoPlayer.requestFocus();
            
            // Auto-start playback
            videoPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(MediaPlayer mp) {
                    updateStatus("Video ready to play");
                }
            });
            
            videoPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    updateStatus("Video playback completed");
                }
            });
            
        } catch (Exception e) {
            updateStatus("Error loading video: " + e.getMessage());
        }
    }
    
    /**
     * Play current video
     */
    private void playVideo() {
        if (currentVideoUri != null) {
            try {
                if (!videoPlayer.isPlaying()) {
                    videoPlayer.start();
                    updateStatus("Playing video...");
                }
            } catch (Exception e) {
                updateStatus("Error playing video");
            }
        } else {
            Toast.makeText(this, "No video to play", Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Pause current video
     */
    private void pauseVideo() {
        try {
            if (videoPlayer.isPlaying()) {
                videoPlayer.pause();
                updateStatus("Video paused");
            }
        } catch (Exception e) {
            updateStatus("Error pausing video");
        }
    }
    
    /**
     * Load the latest recorded video
     */
    private void loadLatestVideo() {
        Uri latestVideo = VideoUtils.getLatestVideo(this);
        if (latestVideo != null) {
            currentVideoUri = latestVideo;
            setupVideoForPlayback(currentVideoUri);
            updateStatus("Latest V-Log loaded");
        } else {
            updateStatus("No V-Logs found. Record your first one!");
        }
    }
    
    /**
     * Check if app has required permissions
     */
    private boolean hasRequiredPermissions() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
                == PackageManager.PERMISSION_GRANTED &&
               ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) 
                == PackageManager.PERMISSION_GRANTED;
    }
    
    /**
     * Update status text
     */
    private void updateStatus(String message) {
        tvStatus.setText(message);
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, 
                                         int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        switch (requestCode) {
            case CAMERA_PERMISSION_REQUEST_CODE:
                if (grantResults.length > 0 && 
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    updateStatus("Camera permission granted");
                } else {
                    updateStatus("Camera permission denied");
                    Toast.makeText(this, "Camera permission is required for video recording", 
                        Toast.LENGTH_LONG).show();
                }
                break;
                
            case AUDIO_PERMISSION_REQUEST_CODE:
                if (grantResults.length > 0 && 
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    updateStatus("Audio permission granted");
                } else {
                    updateStatus("Audio permission denied");
                    Toast.makeText(this, "Audio permission is required for video recording", 
                        Toast.LENGTH_LONG).show();
                }
                break;
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh latest video when returning to main activity
        loadLatestVideo();
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        // Pause video if playing
        if (videoPlayer != null && videoPlayer.isPlaying()) {
            videoPlayer.pause();
        }
    }
}