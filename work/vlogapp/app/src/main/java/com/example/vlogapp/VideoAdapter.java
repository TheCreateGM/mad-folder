package com.example.vlogapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * VideoAdapter - RecyclerView Adapter for displaying V-Log videos
 * 
 * Features:
 * - Displays video information (title, date, size, duration)
 * - Handles play, share, and delete actions
 * - Updates video list dynamically
 */
public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoViewHolder> {
    
    private List<File> videoFiles;
    private VideoClickListener clickListener;
    
    /**
     * Interface for handling video item clicks
     */
    public interface VideoClickListener {
        void onPlayClick(File videoFile);
        void onShareClick(File videoFile);
        void onDeleteClick(File videoFile);
    }
    
    /**
     * Constructor
     */
    public VideoAdapter(VideoClickListener clickListener) {
        this.videoFiles = new ArrayList<>();
        this.clickListener = clickListener;
    }
    
    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_video, parent, false);
        return new VideoViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        File videoFile = videoFiles.get(position);
        holder.bind(videoFile, clickListener);
    }
    
    @Override
    public int getItemCount() {
        return videoFiles.size();
    }
    
    /**
     * Update the video list and refresh the adapter
     */
    public void updateVideoList(List<File> newVideoFiles) {
        this.videoFiles.clear();
        this.videoFiles.addAll(newVideoFiles);
        notifyDataSetChanged();
    }
    
    /**
     * ViewHolder class for video items
     */
    public static class VideoViewHolder extends RecyclerView.ViewHolder {
        
        // UI Components
        private TextView tvVideoTitle;
        private TextView tvVideoDate;
        private TextView tvVideoDuration;
        private TextView tvVideoSize;
        private TextView tvVideoQuality;
        private Button btnPlayVideo;
        private Button btnShareVideo;
        private Button btnDeleteVideo;
        
        public VideoViewHolder(@NonNull View itemView) {
            super(itemView);
            
            // Initialize views
            tvVideoTitle = itemView.findViewById(R.id.tv_video_title);
            tvVideoDate = itemView.findViewById(R.id.tv_video_date);
            tvVideoDuration = itemView.findViewById(R.id.tv_video_duration);
            tvVideoSize = itemView.findViewById(R.id.tv_video_size);
            tvVideoQuality = itemView.findViewById(R.id.tv_video_quality);
            btnPlayVideo = itemView.findViewById(R.id.btn_play_video);
            btnShareVideo = itemView.findViewById(R.id.btn_share_video);
            btnDeleteVideo = itemView.findViewById(R.id.btn_delete_video);
        }
        
        /**
         * Bind video data to the view holder
         */
        public void bind(File videoFile, VideoClickListener clickListener) {
            // Set video title (extract from filename)
            String fileName = videoFile.getName();
            String videoTitle = generateVideoTitle(fileName);
            tvVideoTitle.setText(videoTitle);
            
            // Set video date
            String formattedDate = VideoUtils.getFormattedDate(videoFile);
            tvVideoDate.setText(formattedDate);
            
            // Set video duration (estimated)
            String duration = VideoUtils.getEstimatedDuration(videoFile);
            tvVideoDuration.setText(duration);
            
            // Set video size
            double sizeMB = VideoUtils.getVideoSizeMB(videoFile);
            String sizeText;
            if (sizeMB < 1.0) {
                sizeText = String.format("%.0f KB", sizeMB * 1024);
            } else {
                sizeText = String.format("%.1f MB", sizeMB);
            }
            tvVideoSize.setText(sizeText);
            
            // Set video quality (based on file size estimation)
            String quality = determineVideoQuality(sizeMB);
            tvVideoQuality.setText(quality);
            
            // Set click listeners
            btnPlayVideo.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onPlayClick(videoFile);
                }
            });
            
            btnShareVideo.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onShareClick(videoFile);
                }
            });
            
            btnDeleteVideo.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onDeleteClick(videoFile);
                }
            });
            
            // Set item click listener for entire card
            itemView.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onPlayClick(videoFile);
                }
            });
        }
        
        /**
         * Generate a user-friendly video title from filename
         */
        private String generateVideoTitle(String fileName) {
            // Remove extension
            String nameWithoutExt = fileName.replaceAll("\\.(mp4|MP4)$", "");
            
            // Extract timestamp if present (format: vlog_YYYYMMDD_HHMMSS)
            if (nameWithoutExt.matches("vlog_\\d{8}_\\d{6}")) {
                String datePart = nameWithoutExt.substring(5, 13); // YYYYMMDD
                String timePart = nameWithoutExt.substring(14, 20); // HHMMSS
                
                // Format: V-Log YYYY-MM-DD
                String year = datePart.substring(0, 4);
                String month = datePart.substring(4, 6);
                String day = datePart.substring(6, 8);
                
                String hour = timePart.substring(0, 2);
                String minute = timePart.substring(2, 4);
                
                return String.format("V-Log %s-%s-%s %s:%s", year, month, day, hour, minute);
            }
            
            // Fallback: capitalize first letter and replace underscores
            return nameWithoutExt.substring(0, 1).toUpperCase() + 
                   nameWithoutExt.substring(1).replace("_", " ");
        }
        
        /**
         * Determine video quality based on file size
         */
        private String determineVideoQuality(double sizeMB) {
            if (sizeMB < 5) {
                return "SD";  // Standard Definition
            } else if (sizeMB < 15) {
                return "HD";  // High Definition
            } else {
                return "FHD"; // Full HD
            }
        }
    }
}