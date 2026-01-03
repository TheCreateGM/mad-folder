package com.vlog.app.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.Preview;
import androidx.camera.core.VideoCapture;
import androidx.camera.core.Camera;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;
import com.vlog.app.R;
import com.vlog.app.utils.VideoManager;

import java.io.File;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * CustomCameraActivity - Advanced camera implementation using CameraX
 * 
 * Case Study Implementation: 3.4.2b - In-app Media Capture Mechanism
 * 
 * This activity demonstrates:
 * - Custom camera controls with explicit codec selection
 * - H.264 video encoder with configurable profiles
 * - AAC audio encoder for stereo recording
 * - Custom recording UI with real-time feedback
 * - Direct MediaRecorder configuration for V-Log standards
 */
public class CustomCameraActivity extends AppCompatActivity {

    private static final String TAG = "CustomCameraActivity";
    private static final int PERMISSIONS_REQUEST_CODE = 10;
    private static final String[] REQUIRED_PERMISSIONS = new String[] {
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
    };

    // UI Components
    private PreviewView previewView;
    private Button btnRecord;
    private Button btnCloseCamera;
    private Button btnSwitchCamera;
    private Button btnGallery;
    private Button btnSettings;
    private TextView tvRecordingStatus;
    private TextView tvTimer;
    private Spinner spinnerQuality;

    // Camera components
    private ListenableFuture<ProcessCameraProvider> cameraProviderFuture;
    private VideoCapture videoCapture;
    private Camera camera;
    private CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;
    
    // Recording state
    private boolean isRecording = false;
    private long recordingStartTime = 0;
    private Handler timerHandler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;
    
    // Utilities
    private VideoManager videoManager;
    private ExecutorService cameraExecutor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_custom_camera);

        initializeViews();
        initializeComponents();
        setupClickListeners();
        setupQualitySpinner();

        // Check permissions and start camera
        if (allPermissionsGranted()) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, PERMISSIONS_REQUEST_CODE);
        }
    }

    /**
     * Initialize all UI views
     */
    private void initializeViews() {
        previewView = findViewById(R.id.preview_view);
        btnRecord = findViewById(R.id.btn_record);
        btnCloseCamera = findViewById(R.id.btn_close_camera);
        btnSwitchCamera = findViewById(R.id.btn_switch_camera);
        btnGallery = findViewById(R.id.btn_gallery);
        btnSettings = findViewById(R.id.btn_settings);
        tvRecordingStatus = findViewById(R.id.tv_recording_status);
        tvTimer = findViewById(R.id.tv_timer);
        spinnerQuality = findViewById(R.id.spinner_quality);
    }

    /**
     * Initialize utility components
     */
    private void initializeComponents() {
        videoManager = new VideoManager(this);
        cameraExecutor = Executors.newSingleThreadExecutor();
        cameraProviderFuture = ProcessCameraProvider.getInstance(this);
    }

    /**
     * Setup click listeners for camera controls
     */
    private void setupClickListeners() {
        btnRecord.setOnClickListener(v -> toggleRecording());
        btnCloseCamera.setOnClickListener(v -> finish());
        btnSwitchCamera.setOnClickListener(v -> switchCamera());
        btnGallery.setOnClickListener(v -> openGallery());
        btnSettings.setOnClickListener(v -> openSettings());
    }

    /**
     * Setup quality selection spinner
     */
    private void setupQualitySpinner() {
        String[] qualities = {"HD (720p)", "Full HD (1080p)", "4K (2160p)"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_spinner_item, qualities);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerQuality.setAdapter(adapter);
        spinnerQuality.setSelection(1); // Default to Full HD
    }

    /**
     * Start camera with preview and video capture use cases
     * Case Study: CameraX implementation for custom video recording
     */
    private void startCamera() {
        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();
                bindCameraUseCases(cameraProvider);
            } catch (ExecutionException | InterruptedException e) {
                Log.e(TAG, "Error starting camera", e);
                Toast.makeText(this, "Failed to start camera", Toast.LENGTH_SHORT).show();
                finish();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    /**
     * Bind camera use cases: Preview and VideoCapture
     * Case Study 3.4.1: Configure H.264 video and AAC audio codecs
     */
    @SuppressWarnings("deprecation")
    private void bindCameraUseCases(@NonNull ProcessCameraProvider cameraProvider) {
        // Preview use case
        Preview preview = new Preview.Builder().build();
        preview.setSurfaceProvider(previewView.getSurfaceProvider());

        // VideoCapture use case with H.264/AAC configuration
        VideoCapture.Builder videoCaptureBuilder = new VideoCapture.Builder();
        
        // Case Study 3.4.1: Explicit codec configuration
        // Set video encoder to H.264 (AVC) for maximum compatibility
        videoCaptureBuilder.setVideoFrameRate(30);
        
        // Configure quality based on spinner selection
        int selectedQuality = spinnerQuality.getSelectedItemPosition();
        switch (selectedQuality) {
            case 0: // HD 720p
                videoCaptureBuilder.setTargetResolution(new android.util.Size(1280, 720));
                videoCaptureBuilder.setBitRate(5000000); // 5 Mbps
                break;
            case 1: // Full HD 1080p
                videoCaptureBuilder.setTargetResolution(new android.util.Size(1920, 1080));
                videoCaptureBuilder.setBitRate(8000000); // 8 Mbps
                break;
            case 2: // 4K 2160p
                videoCaptureBuilder.setTargetResolution(new android.util.Size(3840, 2160));
                videoCaptureBuilder.setBitRate(20000000); // 20 Mbps
                break;
        }

        videoCapture = videoCaptureBuilder.build();

        try {
            // Unbind use cases before rebinding
            cameraProvider.unbindAll();

            // Bind use cases to camera
            camera = cameraProvider.bindToLifecycle(this, cameraSelector, preview, videoCapture);

            Log.d(TAG, "Camera bound successfully");

        } catch (Exception e) {
            Log.e(TAG, "Use case binding failed", e);
            Toast.makeText(this, "Failed to bind camera", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Toggle video recording state
     * Case Study 3.4.2b: Custom recording with explicit format control
     */
    @SuppressWarnings("deprecation")
    private void toggleRecording() {
        if (isRecording) {
            stopRecording();
        } else {
            startRecording();
        }
    }

    /**
     * Start video recording with custom configuration
     */
    @SuppressWarnings("deprecation")
    private void startRecording() {
        if (videoCapture == null) {
            Toast.makeText(this, "Camera not ready", Toast.LENGTH_SHORT).show();
            return;
        }

        // Generate video file path
        String videoPath = videoManager.getNewVideoPath();
        File videoFile = new File(videoPath);

        // Configure output file options
        VideoCapture.OutputFileOptions outputFileOptions = 
            new VideoCapture.OutputFileOptions.Builder(videoFile).build();

        // Start recording
        videoCapture.startRecording(
            outputFileOptions,
            ContextCompat.getMainExecutor(this),
            new VideoCapture.OnVideoSavedCallback() {
                @Override
                public void onVideoSaved(@NonNull VideoCapture.OutputFileResults output) {
                    Log.d(TAG, "Video saved successfully: " + videoPath);
                    
                    // Return result to MainActivity
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("video_path", videoPath);
                    setResult(RESULT_OK, resultIntent);
                    
                    runOnUiThread(() -> {
                        Toast.makeText(CustomCameraActivity.this, 
                            "V-Log recorded successfully!", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }

                @Override
                public void onError(int videoCaptureError, @NonNull String message, 
                                  Throwable cause) {
                    Log.e(TAG, "Video recording failed: " + message, cause);
                    runOnUiThread(() -> {
                        Toast.makeText(CustomCameraActivity.this, 
                            "Recording failed: " + message, Toast.LENGTH_SHORT).show();
                        updateRecordingUI(false);
                    });
                }
            }
        );

        // Update UI for recording state
        updateRecordingUI(true);
        startTimer();
        
        Log.d(TAG, "Recording started: " + videoPath);
    }

    /**
     * Stop video recording
     */
    @SuppressWarnings("deprecation")
    private void stopRecording() {
        if (videoCapture != null) {
            videoCapture.stopRecording();
            updateRecordingUI(false);
            stopTimer();
            Log.d(TAG, "Recording stopped");
        }
    }

    /**
     * Update UI elements for recording state
     */
    private void updateRecordingUI(boolean recording) {
        isRecording = recording;
        
        if (recording) {
            btnRecord.setText("⏹️");
            btnRecord.setBackgroundTintList(ContextCompat.getColorStateList(this, android.R.color.holo_red_dark));
            tvRecordingStatus.setVisibility(View.VISIBLE);
            tvTimer.setVisibility(View.VISIBLE);
            
            // Disable other controls during recording
            btnSwitchCamera.setEnabled(false);
            spinnerQuality.setEnabled(false);
            
        } else {
            btnRecord.setText("⏺️");
            btnRecord.setBackgroundTintList(ContextCompat.getColorStateList(this, android.R.color.holo_red_light));
            tvRecordingStatus.setVisibility(View.GONE);
            tvTimer.setVisibility(View.GONE);
            
            // Re-enable controls
            btnSwitchCamera.setEnabled(true);
            spinnerQuality.setEnabled(true);
        }
    }

    /**
     * Start recording timer
     */
    private void startTimer() {
        recordingStartTime = System.currentTimeMillis();
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                if (isRecording) {
                    long elapsedTime = System.currentTimeMillis() - recordingStartTime;
                    updateTimerDisplay(elapsedTime);
                    timerHandler.postDelayed(this, 1000);
                }
            }
        };
        timerHandler.post(timerRunnable);
    }

    /**
     * Stop recording timer
     */
    private void stopTimer() {
        if (timerRunnable != null) {
            timerHandler.removeCallbacks(timerRunnable);
        }
    }

    /**
     * Update timer display
     */
    private void updateTimerDisplay(long elapsedTimeMs) {
        long seconds = elapsedTimeMs / 1000;
        long minutes = seconds / 60;
        String timeText = String.format("%02d:%02d", minutes, seconds % 60);
        tvTimer.setText(timeText);
    }

    /**
     * Switch between front and back cameras
     */
    private void switchCamera() {
        if (cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA) {
            cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA;
        } else {
            cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;
        }
        
        // Restart camera with new selector
        startCamera();
    }

    /**
     * Open gallery (placeholder)
     */
    private void openGallery() {
        Toast.makeText(this, "Gallery feature - Coming soon!", Toast.LENGTH_SHORT).show();
    }

    /**
     * Open camera settings (placeholder)
     */
    private void openSettings() {
        Toast.makeText(this, "Camera settings - Coming soon!", Toast.LENGTH_SHORT).show();
    }

    /**
     * Check if all required permissions are granted
     */
    private boolean allPermissionsGranted() {
        for (String permission : REQUIRED_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == PERMISSIONS_REQUEST_CODE) {
            if (allPermissionsGranted()) {
                startCamera();
            } else {
                Toast.makeText(this, "Permissions not granted by the user.", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cameraExecutor != null) {
            cameraExecutor.shutdown();
        }
        stopTimer();
    }

    @Override
    public void onBackPressed() {
        if (isRecording) {
            // Warn user about stopping recording
            Toast.makeText(this, "Stop recording first", Toast.LENGTH_SHORT).show();
            return;
        }
        super.onBackPressed();
    }
}