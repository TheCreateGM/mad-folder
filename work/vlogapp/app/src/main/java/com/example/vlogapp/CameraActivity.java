package com.example.vlogapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.hardware.Camera;
import android.media.CamcorderProfile;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * CameraActivity for V-Log Video Diary App
 * 
 * Implementation of 3.4.2b - In-app Mechanism using MediaRecorder
 * 
 * Features:
 * - Custom camera preview using SurfaceView
 * - MediaRecorder for H.264/MP4 video recording
 * - Recording timer and status indicators
 * - Camera switching (front/back)
 * - Full control over video quality and format
 */
@SuppressWarnings("deprecation") // Using Camera API for educational purposes
public class CameraActivity extends AppCompatActivity implements SurfaceHolder.Callback {

    private static final String TAG = "CameraActivity";
    
    // UI Components
    private SurfaceView cameraPreview;
    private SurfaceHolder surfaceHolder;
    private Button btnRecord;
    private Button btnSwitchCamera;
    private Button btnBack;
    private TextView tvRecordingStatus;
    private TextView tvRecordingTimer;
    private TextView tvInstructions;
    private View recordingIndicator;
    
    // Camera and Recording
    private Camera camera;
    private MediaRecorder mediaRecorder;
    private boolean isRecording = false;
    private boolean isCameraConfigured = false;
    private int currentCameraId = Camera.CameraInfo.CAMERA_FACING_BACK;
    
    // Recording Timer
    private Handler timerHandler;
    private Runnable timerRunnable;
    private long recordingStartTime;
    
    // Output File
    private File currentVideoFile;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_camera);
        
        initializeViews();
        setupSurfaceView();
        setupClickListeners();
        setupTimer();
        
        // Check permissions before initializing camera
        if (hasRequiredPermissions()) {
            initializeCamera();
        } else {
            finish(); // Return to main activity if no permissions
        }
    }
    
    /**
     * Initialize all UI components
     */
    private void initializeViews() {
        cameraPreview = findViewById(R.id.camera_preview);
        btnRecord = findViewById(R.id.btn_record);
        btnSwitchCamera = findViewById(R.id.btn_switch_camera);
        btnBack = findViewById(R.id.btn_back);
        tvRecordingStatus = findViewById(R.id.tv_recording_status);
        tvRecordingTimer = findViewById(R.id.tv_recording_timer);
        tvInstructions = findViewById(R.id.tv_instructions);
        recordingIndicator = findViewById(R.id.view_recording_indicator);
    }
    
    /**
     * Setup SurfaceView for camera preview
     */
    private void setupSurfaceView() {
        surfaceHolder = cameraPreview.getHolder();
        surfaceHolder.addCallback(this);
        surfaceHolder.setType(SurfaceHolder.SURFACE_TYPE_PUSH_BUFFERS);
    }
    
    /**
     * Setup click listeners for buttons
     */
    private void setupClickListeners() {
        btnRecord.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isRecording) {
                    stopRecording();
                } else {
                    startRecording();
                }
            }
        });
        
        btnSwitchCamera.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchCamera();
            }
        });
        
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
    
    /**
     * Setup recording timer
     */
    private void setupTimer() {
        timerHandler = new Handler(Looper.getMainLooper());
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                if (isRecording) {
                    long elapsedMillis = System.currentTimeMillis() - recordingStartTime;
                    int seconds = (int) (elapsedMillis / 1000);
                    int minutes = seconds / 60;
                    seconds = seconds % 60;
                    
                    String timeString = String.format("%02d:%02d", minutes, seconds);
                    tvRecordingTimer.setText(timeString);
                    
                    // Continue updating every second
                    timerHandler.postDelayed(this, 1000);
                }
            }
        };
    }
    
    /**
     * Initialize camera with proper configuration
     */
    private void initializeCamera() {
        try {
            // Get number of cameras
            int numberOfCameras = Camera.getNumberOfCameras();
            if (numberOfCameras == 0) {
                Toast.makeText(this, "No camera available", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            
            // Use front camera if available, otherwise back camera
            if (numberOfCameras > 1) {
                currentCameraId = Camera.CameraInfo.CAMERA_FACING_FRONT;
            } else {
                currentCameraId = Camera.CameraInfo.CAMERA_FACING_BACK;
            }
            
            openCamera();
            
        } catch (Exception e) {
            Log.e(TAG, "Error initializing camera: " + e.getMessage());
            Toast.makeText(this, "Camera initialization failed", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
    
    /**
     * Open and configure camera
     */
    private void openCamera() {
        try {
            if (camera != null) {
                camera.release();
            }
            
            camera = Camera.open(currentCameraId);
            
            // Configure camera parameters
            Camera.Parameters parameters = camera.getParameters();
            
            // Set optimal preview and video sizes
            configureCamera(parameters);
            
            camera.setParameters(parameters);
            
            // Set camera display orientation
            camera.setDisplayOrientation(90);
            
            updateStatus("Camera ready");
            
        } catch (Exception e) {
            Log.e(TAG, "Error opening camera: " + e.getMessage());
            Toast.makeText(this, "Failed to open camera", Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Configure camera parameters for optimal video recording
     */
    private void configureCamera(Camera.Parameters parameters) {
        // Get supported preview sizes
        List<Camera.Size> previewSizes = parameters.getSupportedPreviewSizes();
        List<Camera.Size> videoSizes = parameters.getSupportedVideoSizes();
        
        // Find optimal sizes (prefer 1080p or 720p)
        Camera.Size optimalPreviewSize = getOptimalSize(previewSizes, 1920, 1080);
        Camera.Size optimalVideoSize = null;
        
        if (videoSizes != null) {
            optimalVideoSize = getOptimalSize(videoSizes, 1920, 1080);
        }
        
        // Set preview size
        if (optimalPreviewSize != null) {
            parameters.setPreviewSize(optimalPreviewSize.width, optimalPreviewSize.height);
            Log.d(TAG, "Preview size: " + optimalPreviewSize.width + "x" + optimalPreviewSize.height);
        }
        
        // Set focus mode
        List<String> focusModes = parameters.getSupportedFocusModes();
        if (focusModes.contains(Camera.Parameters.FOCUS_MODE_CONTINUOUS_VIDEO)) {
            parameters.setFocusMode(Camera.Parameters.FOCUS_MODE_CONTINUOUS_VIDEO);
        } else if (focusModes.contains(Camera.Parameters.FOCUS_MODE_AUTO)) {
            parameters.setFocusMode(Camera.Parameters.FOCUS_MODE_AUTO);
        }
        
        isCameraConfigured = true;
    }
    
    /**
     * Find optimal camera size based on target dimensions
     */
    private Camera.Size getOptimalSize(List<Camera.Size> sizes, int targetWidth, int targetHeight) {
        if (sizes == null) return null;
        
        Camera.Size optimalSize = null;
        double targetRatio = (double) targetWidth / targetHeight;
        double minDiff = Double.MAX_VALUE;
        
        // Find size with aspect ratio closest to target and resolution closest to target
        for (Camera.Size size : sizes) {
            double ratio = (double) size.width / size.height;
            double ratioDiff = Math.abs(ratio - targetRatio);
            double sizeDiff = Math.abs(size.width - targetWidth) + Math.abs(size.height - targetHeight);
            double totalDiff = ratioDiff + (sizeDiff / 10000.0); // Weight size difference less
            
            if (totalDiff < minDiff) {
                minDiff = totalDiff;
                optimalSize = size;
            }
        }
        
        return optimalSize;
    }
    
    /**
     * Switch between front and back cameras
     */
    private void switchCamera() {
        if (isRecording) {
            Toast.makeText(this, "Cannot switch camera while recording", Toast.LENGTH_SHORT).show();
            return;
        }
        
        int numberOfCameras = Camera.getNumberOfCameras();
        if (numberOfCameras <= 1) {
            Toast.makeText(this, "Only one camera available", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Switch camera ID
        if (currentCameraId == Camera.CameraInfo.CAMERA_FACING_BACK) {
            currentCameraId = Camera.CameraInfo.CAMERA_FACING_FRONT;
        } else {
            currentCameraId = Camera.CameraInfo.CAMERA_FACING_BACK;
        }
        
        // Restart camera preview
        openCamera();
        if (surfaceHolder.getSurface().isValid()) {
            startCameraPreview();
        }
    }
    
    /**
     * Start video recording using MediaRecorder
     * Implementation of 3.4.2b - In-app mechanism
     */
    private void startRecording() {
        try {
            if (!isCameraConfigured) {
                Toast.makeText(this, "Camera not ready", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // Create output file
            currentVideoFile = VideoUtils.createVideoFile(this);
            
            // Setup MediaRecorder
            mediaRecorder = new MediaRecorder();
            
            // Step 1: Unlock camera and set it to MediaRecorder
            camera.unlock();
            mediaRecorder.setCamera(camera);
            
            // Step 2: Set sources
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.CAMCORDER);
            mediaRecorder.setVideoSource(MediaRecorder.VideoSource.CAMERA);
            
            // Step 3: Set output format (MP4 container)
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            
            // Step 4: Set encoders (H.264 video, AAC audio)
            mediaRecorder.setVideoEncoder(MediaRecorder.VideoEncoder.H264);
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            
            // Step 5: Set video parameters
            configureMediaRecorder();
            
            // Step 6: Set output file
            mediaRecorder.setOutputFile(currentVideoFile.getAbsolutePath());
            
            // Step 7: Set preview display
            mediaRecorder.setPreviewDisplay(surfaceHolder.getSurface());
            
            // Step 8: Prepare and start recording
            mediaRecorder.prepare();
            mediaRecorder.start();
            
            // Update UI
            isRecording = true;
            recordingStartTime = System.currentTimeMillis();
            updateRecordingUI(true);
            startTimer();
            
            updateStatus("Recording started");
            Log.d(TAG, "Recording started: " + currentVideoFile.getAbsolutePath());
            
        } catch (Exception e) {
            Log.e(TAG, "Error starting recording: " + e.getMessage());
            Toast.makeText(this, "Failed to start recording: " + e.getMessage(), 
                Toast.LENGTH_SHORT).show();
            
            // Cleanup on failure
            if (mediaRecorder != null) {
                mediaRecorder.release();
                mediaRecorder = null;
            }
            if (camera != null) {
                camera.lock();
            }
        }
    }
    
    /**
     * Configure MediaRecorder with optimal settings for V-Log recording
     * Implements 3.4.1 requirements: H.264 codec in MP4 container
     */
    private void configureMediaRecorder() {
        // Video settings for H.264/MP4 compatibility
        mediaRecorder.setVideoEncodingBitRate(5000000); // 5 Mbps for good quality
        mediaRecorder.setVideoFrameRate(30);
        mediaRecorder.setVideoSize(1920, 1080); // 1080p resolution
        
        // Audio settings for AAC compatibility  
        mediaRecorder.setAudioEncodingBitRate(96000); // 96 kbps
        mediaRecorder.setAudioSamplingRate(44100); // 44.1 kHz
        
        // Maximum duration: 5 minutes for V-Log entries
        mediaRecorder.setMaxDuration(300000); // 5 minutes in milliseconds
        
        // Set orientation
        if (currentCameraId == Camera.CameraInfo.CAMERA_FACING_FRONT) {
            mediaRecorder.setOrientationHint(270);
        } else {
            mediaRecorder.setOrientationHint(90);
        }
    }
    
    /**
     * Stop video recording
     */
    private void stopRecording() {
        try {
            if (mediaRecorder != null && isRecording) {
                mediaRecorder.stop();
                mediaRecorder.release();
                mediaRecorder = null;
                
                // Re-acquire camera lock
                camera.lock();
                
                // Update UI
                isRecording = false;
                updateRecordingUI(false);
                stopTimer();
                
                updateStatus("Recording saved successfully!");
                
                Toast.makeText(this, "V-Log saved: " + currentVideoFile.getName(), 
                    Toast.LENGTH_LONG).show();
                
                Log.d(TAG, "Recording stopped and saved: " + currentVideoFile.getAbsolutePath());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error stopping recording: " + e.getMessage());
            Toast.makeText(this, "Error stopping recording", Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Update UI elements for recording state
     */
    private void updateRecordingUI(boolean recording) {
        if (recording) {
            btnRecord.setText("■"); // Stop symbol
            btnRecord.setBackgroundColor(ContextCompat.getColor(this, android.R.color.darker_gray));
            tvRecordingTimer.setVisibility(View.VISIBLE);
            recordingIndicator.setVisibility(View.VISIBLE);
            tvInstructions.setVisibility(View.GONE);
            btnSwitchCamera.setEnabled(false);
        } else {
            btnRecord.setText("●"); // Record symbol
            btnRecord.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
            tvRecordingTimer.setVisibility(View.GONE);
            recordingIndicator.setVisibility(View.GONE);
            tvInstructions.setVisibility(View.VISIBLE);
            btnSwitchCamera.setEnabled(true);
        }
    }
    
    /**
     * Start recording timer
     */
    private void startTimer() {
        tvRecordingTimer.setText("00:00");
        timerHandler.post(timerRunnable);
    }
    
    /**
     * Stop recording timer
     */
    private void stopTimer() {
        timerHandler.removeCallbacks(timerRunnable);
    }
    
    /**
     * Update status text
     */
    private void updateStatus(String message) {
        tvRecordingStatus.setText(message);
    }
    
    /**
     * Start camera preview
     */
    private void startCameraPreview() {
        try {
            if (camera != null && surfaceHolder.getSurface().isValid()) {
                camera.setPreviewDisplay(surfaceHolder);
                camera.startPreview();
                Log.d(TAG, "Camera preview started");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error starting camera preview: " + e.getMessage());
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
    
    // SurfaceHolder.Callback methods
    
    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        Log.d(TAG, "Surface created");
        if (camera != null) {
            startCameraPreview();
        }
    }
    
    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        Log.d(TAG, "Surface changed: " + width + "x" + height);
        if (camera != null) {
            camera.stopPreview();
            startCameraPreview();
        }
    }
    
    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        Log.d(TAG, "Surface destroyed");
        // Camera will be released in onPause()
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        if (camera == null && hasRequiredPermissions()) {
            initializeCamera();
        }
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        
        // Stop recording if active
        if (isRecording) {
            stopRecording();
        }
        
        // Release camera
        if (camera != null) {
            camera.stopPreview();
            camera.release();
            camera = null;
        }
        
        // Stop timer
        stopTimer();
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        
        // Cleanup MediaRecorder
        if (mediaRecorder != null) {
            mediaRecorder.release();
            mediaRecorder = null;
        }
        
        // Cleanup timer
        if (timerHandler != null) {
            timerHandler.removeCallbacks(timerRunnable);
        }
    }
}