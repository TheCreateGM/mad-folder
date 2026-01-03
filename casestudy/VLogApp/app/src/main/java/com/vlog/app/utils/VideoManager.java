package com.vlog.app.utils;

import android.content.Context;
import android.database.Cursor;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.provider.MediaStore;
import android.provider.OpenableColumns;

import com.vlog.app.models.VLogVideo;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * VideoManager - Utility class for managing V-Log video files
 * 
 * Responsibilities:
 * - File storage and organization
 * - Video metadata extraction
 * - File format validation (MP4/H.264/AAC compliance)
 * - Storage statistics calculation
 * 
 * Case Study: 3.4.1 Media Container & Codecs Analysis Implementation
 */
public class VideoManager {

    private static final String VIDEO_DIRECTORY = "VLog_Videos";
    private static final String VIDEO_FILE_EXTENSION = ".mp4";
    
    // Supported formats for case study analysis
    private static final String[] SUPPORTED_VIDEO_CODECS = {"h264", "avc"};
    private static final String[] SUPPORTED_AUDIO_CODECS = {"aac"};
    private static final String[] SUPPORTED_CONTAINERS = {"mp4"};

    private Context context;
    private File videoDirectory;

    public VideoManager(Context context) {
        this.context = context;
        initializeVideoDirectory();
    }

    /**
     * Initialize the video storage directory
     */
    private void initializeVideoDirectory() {
        // Create app-specific directory for videos
        videoDirectory = new File(context.getExternalFilesDir(null), VIDEO_DIRECTORY);
        if (!videoDirectory.exists()) {
            videoDirectory.mkdirs();
        }
    }

    /**
     * Save video from URI to app's directory
     * Case Study: Handling videos from built-in camera intent
     */
    public String saveVideoFromUri(Uri videoUri) {
        try {
            // Generate unique filename
            String filename = generateVideoFilename();
            File destinationFile = new File(videoDirectory, filename);

            // Copy video file from URI to app directory
            FileInputStream inputStream = (FileInputStream) context.getContentResolver()
                .openInputStream(videoUri);
            FileOutputStream outputStream = new FileOutputStream(destinationFile);

            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            inputStream.close();
            outputStream.close();

            // Verify video format compliance (Case Study 3.4.1)
            if (isVideoFormatCompliant(destinationFile.getAbsolutePath())) {
                return destinationFile.getAbsolutePath();
            } else {
                // Delete non-compliant video
                destinationFile.delete();
                return null;
            }

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Generate unique filename for video
     */
    public String generateVideoFilename() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("VLog_yyyyMMdd_HHmmss", Locale.US);
        return dateFormat.format(new Date()) + VIDEO_FILE_EXTENSION;
    }

    /**
     * Get path for new custom camera video
     */
    public String getNewVideoPath() {
        String filename = generateVideoFilename();
        return new File(videoDirectory, filename).getAbsolutePath();
    }

    /**
     * Case Study 3.4.1: Verify video format compliance
     * Check if video uses supported container (MP4) and codecs (H.264/AAC)
     */
    public boolean isVideoFormatCompliant(String videoPath) {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(videoPath);
            
            // Check container format
            String mimeType = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE);
            if (!mimeType.contains("mp4")) {
                return false;
            }

            // Check video codec
            String videoCodec = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_CODEC);
            if (videoCodec != null) {
                videoCodec = videoCodec.toLowerCase();
                boolean videoSupported = false;
                for (String codec : SUPPORTED_VIDEO_CODECS) {
                    if (videoCodec.contains(codec)) {
                        videoSupported = true;
                        break;
                    }
                }
                if (!videoSupported) {
                    return false;
                }
            }

            // Check audio codec
            String audioCodec = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_AUDIO_CODEC);
            if (audioCodec != null) {
                audioCodec = audioCodec.toLowerCase();
                boolean audioSupported = false;
                for (String codec : SUPPORTED_AUDIO_CODECS) {
                    if (audioCodec.contains(codec)) {
                        audioSupported = true;
                        break;
                    }
                }
                if (!audioSupported) {
                    return false;
                }
            }

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try {
                retriever.release();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Get all V-Log videos
     */
    public List<VLogVideo> getAllVideos() {
        List<VLogVideo> videos = new ArrayList<>();
        
        if (videoDirectory.exists() && videoDirectory.isDirectory()) {
            File[] videoFiles = videoDirectory.listFiles((dir, name) -> 
                name.toLowerCase().endsWith(VIDEO_FILE_EXTENSION));
            
            if (videoFiles != null) {
                for (File videoFile : videoFiles) {
                    VLogVideo video = createVLogVideoFromFile(videoFile);
                    if (video != null) {
                        videos.add(video);
                    }
                }
            }
        }
        
        // Sort by creation date (newest first)
        videos.sort((v1, v2) -> Long.compare(v2.getDateCreated(), v1.getDateCreated()));
        
        return videos;
    }

    /**
     * Create VLogVideo object from file
     */
    private VLogVideo createVLogVideoFromFile(File videoFile) {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(videoFile.getAbsolutePath());
            
            // Extract metadata
            String durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            String widthStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH);
            String heightStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT);
            String bitrateStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE);

            long duration = durationStr != null ? Long.parseLong(durationStr) : 0;
            int width = widthStr != null ? Integer.parseInt(widthStr) : 0;
            int height = heightStr != null ? Integer.parseInt(heightStr) : 0;
            int bitrate = bitrateStr != null ? Integer.parseInt(bitrateStr) : 0;

            // Create VLogVideo object
            VLogVideo video = new VLogVideo();
            video.setFilePath(videoFile.getAbsolutePath());
            video.setFileName(videoFile.getName());
            video.setFileSize(videoFile.length());
            video.setDateCreated(videoFile.lastModified());
            video.setDuration(duration);
            video.setWidth(width);
            video.setHeight(height);
            video.setBitrate(bitrate);

            return video;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            try {
                retriever.release();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Get latest video path
     */
    public String getLatestVideoPath() {
        List<VLogVideo> videos = getAllVideos();
        if (!videos.isEmpty()) {
            return videos.get(0).getFilePath();
        }
        return null;
    }

    /**
     * Get total number of videos
     */
    public int getVideoCount() {
        return getAllVideos().size();
    }

    /**
     * Get total duration of all videos (in milliseconds)
     */
    public long getTotalDuration() {
        long totalDuration = 0;
        for (VLogVideo video : getAllVideos()) {
            totalDuration += video.getDuration();
        }
        return totalDuration;
    }

    /**
     * Get total storage used by videos (in bytes)
     */
    public long getTotalStorageUsed() {
        long totalSize = 0;
        for (VLogVideo video : getAllVideos()) {
            totalSize += video.getFileSize();
        }
        return totalSize;
    }

    /**
     * Format duration for display
     */
    public static String formatDuration(long durationMs) {
        long seconds = durationMs / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;

        if (hours > 0) {
            return String.format(Locale.US, "%d:%02d:%02d", hours, minutes % 60, seconds % 60);
        } else {
            return String.format(Locale.US, "%d:%02d", minutes, seconds % 60);
        }
    }

    /**
     * Format file size for display
     */
    public static String formatFileSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        } else if (bytes < 1024 * 1024) {
            return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        } else if (bytes < 1024 * 1024 * 1024) {
            return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
        } else {
            return String.format(Locale.US, "%.1f GB", bytes / (1024.0 * 1024.0 * 1024.0));
        }
    }

    /**
     * Delete video file
     */
    public boolean deleteVideo(String filePath) {
        File videoFile = new File(filePath);
        if (videoFile.exists()) {
            return videoFile.delete();
        }
        return false;
    }

    /**
     * Check if there's enough storage space for recording
     * @param estimatedSizeBytes Estimated size needed for recording
     * @return true if there's enough space
     */
    public boolean hasEnoughStorageSpace(long estimatedSizeBytes) {
        long freeSpace = videoDirectory.getFreeSpace();
        return freeSpace > estimatedSizeBytes;
    }

    /**
     * Get video directory path
     */
    public String getVideoDirectoryPath() {
        return videoDirectory.getAbsolutePath();
    }

    /**
     * Case Study: Get codec information for a video file
     * Used for educational analysis of media formats
     */
    public String getVideoCodecInfo(String videoPath) {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        StringBuilder info = new StringBuilder();
        
        try {
            retriever.setDataSource(videoPath);
            
            info.append("Container: ").append(
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE)).append("\n");
            info.append("Video Codec: ").append(
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_CODEC)).append("\n");
            info.append("Audio Codec: ").append(
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_AUDIO_CODEC)).append("\n");
            info.append("Duration: ").append(
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)).append("ms\n");
            info.append("Resolution: ").append(
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)).append("x").append(
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)).append("\n");
            info.append("Bitrate: ").append(
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)).append(" bps");

        } catch (Exception e) {
            info.append("Error retrieving codec information: ").append(e.getMessage());
        } finally {
            try {
                retriever.release();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return info.toString();
    }
}