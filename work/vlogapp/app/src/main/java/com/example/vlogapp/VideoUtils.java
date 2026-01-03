package com.example.vlogapp;

import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * VideoUtils - Utility class for video file management
 * 
 * Handles:
 * - Saving videos to app-specific storage
 * - Retrieving video files
 * - File naming with timestamps
 * - Directory management
 */
public class VideoUtils {
    
    private static final String TAG = "VideoUtils";
    private static final String VLOG_FOLDER = "vlogs";
    private static final String VIDEO_EXTENSION = ".mp4";
    
    /**
     * Get the V-Log directory in app's private storage
     */
    public static File getVlogDirectory(Context context) {
        File appDir = new File(context.getFilesDir(), VLOG_FOLDER);
        if (!appDir.exists()) {
            if (appDir.mkdirs()) {
                Log.d(TAG, "Created V-Log directory: " + appDir.getAbsolutePath());
            } else {
                Log.e(TAG, "Failed to create V-Log directory");
            }
        }
        return appDir;
    }
    
    /**
     * Generate a unique filename for a V-Log video
     */
    public static String generateVlogFilename() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault());
        String timestamp = sdf.format(new Date());
        return "vlog_" + timestamp + VIDEO_EXTENSION;
    }
    
    /**
     * Save video from URI to app's private storage
     * Returns the URI of the saved file
     */
    public static Uri saveVideoToAppStorage(Context context, Uri sourceUri) {
        try {
            File vlogDir = getVlogDirectory(context);
            String filename = generateVlogFilename();
            File destinationFile = new File(vlogDir, filename);
            
            // Copy video data
            InputStream inputStream = context.getContentResolver().openInputStream(sourceUri);
            if (inputStream == null) {
                Log.e(TAG, "Could not open input stream for URI: " + sourceUri);
                return null;
            }
            
            FileOutputStream outputStream = new FileOutputStream(destinationFile);
            
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            
            inputStream.close();
            outputStream.close();
            
            Log.d(TAG, "Video saved successfully: " + destinationFile.getAbsolutePath());
            return Uri.fromFile(destinationFile);
            
        } catch (IOException e) {
            Log.e(TAG, "Error saving video: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Save video file directly to app storage
     */
    public static File createVideoFile(Context context) {
        File vlogDir = getVlogDirectory(context);
        String filename = generateVlogFilename();
        return new File(vlogDir, filename);
    }
    
    /**
     * Get list of all V-Log video files
     */
    public static List<File> getAllVlogFiles(Context context) {
        File vlogDir = getVlogDirectory(context);
        List<File> videoFiles = new ArrayList<>();
        
        if (vlogDir.exists() && vlogDir.isDirectory()) {
            File[] files = vlogDir.listFiles((dir, name) -> 
                name.toLowerCase().endsWith(VIDEO_EXTENSION));
            
            if (files != null) {
                videoFiles.addAll(Arrays.asList(files));
                // Sort by last modified (newest first)
                Collections.sort(videoFiles, (f1, f2) -> 
                    Long.compare(f2.lastModified(), f1.lastModified()));
            }
        }
        
        Log.d(TAG, "Found " + videoFiles.size() + " V-Log files");
        return videoFiles;
    }
    
    /**
     * Get the latest (most recent) V-Log video
     */
    public static Uri getLatestVideo(Context context) {
        List<File> videoFiles = getAllVlogFiles(context);
        if (!videoFiles.isEmpty()) {
            File latestFile = videoFiles.get(0); // First item (sorted by newest)
            return Uri.fromFile(latestFile);
        }
        return null;
    }
    
    /**
     * Get list of all V-Log video URIs
     */
    public static List<Uri> getAllVlogUris(Context context) {
        List<File> files = getAllVlogFiles(context);
        List<Uri> uris = new ArrayList<>();
        
        for (File file : files) {
            uris.add(Uri.fromFile(file));
        }
        
        return uris;
    }
    
    /**
     * Delete a V-Log video file
     */
    public static boolean deleteVideo(File videoFile) {
        if (videoFile != null && videoFile.exists()) {
            boolean deleted = videoFile.delete();
            Log.d(TAG, "Video deletion " + (deleted ? "successful" : "failed") + 
                ": " + videoFile.getName());
            return deleted;
        }
        return false;
    }
    
    /**
     * Get video file size in MB
     */
    public static double getVideoSizeMB(File videoFile) {
        if (videoFile != null && videoFile.exists()) {
            long sizeBytes = videoFile.length();
            return sizeBytes / (1024.0 * 1024.0);
        }
        return 0;
    }
    
    /**
     * Get formatted file creation date
     */
    public static String getFormattedDate(File videoFile) {
        if (videoFile != null && videoFile.exists()) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy - HH:mm", Locale.getDefault());
            return sdf.format(new Date(videoFile.lastModified()));
        }
        return "Unknown date";
    }
    
    /**
     * Get video duration (requires MediaMetadataRetriever for actual duration)
     * This is a placeholder that returns estimated duration based on file size
     */
    public static String getEstimatedDuration(File videoFile) {
        if (videoFile != null && videoFile.exists()) {
            // Rough estimation: 1MB ≈ 30 seconds for standard quality
            double sizeMB = getVideoSizeMB(videoFile);
            int estimatedSeconds = (int) (sizeMB * 30);
            
            int minutes = estimatedSeconds / 60;
            int seconds = estimatedSeconds % 60;
            
            return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds);
        }
        return "0:00";
    }
    
    /**
     * Clean up old videos (keep only latest N videos)
     */
    public static void cleanupOldVideos(Context context, int keepCount) {
        List<File> videoFiles = getAllVlogFiles(context);
        
        if (videoFiles.size() > keepCount) {
            // Delete oldest videos beyond keepCount
            for (int i = keepCount; i < videoFiles.size(); i++) {
                deleteVideo(videoFiles.get(i));
            }
            Log.d(TAG, "Cleaned up " + (videoFiles.size() - keepCount) + " old videos");
        }
    }
    
    /**
     * Get total storage used by V-Log videos
     */
    public static double getTotalStorageUsedMB(Context context) {
        List<File> videoFiles = getAllVlogFiles(context);
        double totalSizeMB = 0;
        
        for (File file : videoFiles) {
            totalSizeMB += getVideoSizeMB(file);
        }
        
        return totalSizeMB;
    }
    
    /**
     * Check if there are any V-Log videos
     */
    public static boolean hasAnyVideos(Context context) {
        return !getAllVlogFiles(context).isEmpty();
    }
}