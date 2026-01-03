package com.vlog.app.adapters;

import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.vlog.app.R;
import com.vlog.app.models.VLogVideo;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * VideoGridAdapter - RecyclerView adapter for displaying V-Log videos in a grid layout
 * 
 * Features:
 * - Video thumbnail generation from video files
 * - Video metadata display (duration, size, date)
 * - Click and long-click handling for video operations
 * - Efficient view recycling for smooth scrolling
 */
public class VideoGridAdapter extends RecyclerView.Adapter<VideoGridAdapter.VideoViewHolder> {

    private List<VLogVideo> videos;
    private OnVideoClickListener listener;

    /**
     * Interface for handling video item interactions
     */
    public interface OnVideoClickListener {
        void onVideoClick(VLogVideo video);
        void onVideoLongClick(VLogVideo video);
        void onVideoInfo(VLogVideo video);
    }

    public VideoGridAdapter(List<VLogVideo> videos, OnVideoClickListener listener) {
        this.videos = videos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_video_grid, parent, false);
        return new VideoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        VLogVideo video = videos.get(position);
        holder.bind(video, listener);
    }

    @Override
    public int getItemCount() {
        return videos.size();
    }

    /**
     * ViewHolder for video grid items
     */
    public static class VideoViewHolder extends RecyclerView.ViewHolder {
        
        private ImageView ivThumbnail;
        private TextView tvFileName;
        private TextView tvDuration;
        private TextView tvFileSize;
        private TextView tvDate;
        private ImageView ivInfo;

        public VideoViewHolder(@NonNull View itemView) {
            super(itemView);
            initViews();
        }

        private void initViews() {
            ivThumbnail = itemView.findViewById(R.id.iv_thumbnail);
            tvFileName = itemView.findViewById(R.id.tv_file_name);
            tvDuration = itemView.findViewById(R.id.tv_duration);
            tvFileSize = itemView.findViewById(R.id.tv_file_size);
            tvDate = itemView.findViewById(R.id.tv_date);
            ivInfo = itemView.findViewById(R.id.iv_info);
        }

        public void bind(VLogVideo video, OnVideoClickListener listener) {
            // Set video metadata
            tvFileName.setText(getDisplayName(video.getFileName()));
            tvDuration.setText(video.getFormattedDuration());
            tvFileSize.setText(video.getFormattedFileSize());
            tvDate.setText(formatDate(video.getDateCreated()));

            // Generate and set thumbnail
            generateThumbnail(video.getFilePath());

            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onVideoClick(video);
                }
            });

            itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onVideoLongClick(video);
                    return true;
                }
                return false;
            });

            ivInfo.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onVideoInfo(video);
                }
            });
        }

        /**
         * Get display-friendly filename (remove extension and timestamp)
         */
        private String getDisplayName(String fileName) {
            if (fileName.startsWith("VLog_")) {
                // Remove extension
                String nameWithoutExt = fileName.substring(0, fileName.lastIndexOf('.'));
                // Try to extract just the date part for cleaner display
                if (nameWithoutExt.length() > 20) {
                    return nameWithoutExt.substring(5, 17); // Extract date part YYYYMMDD_HHMM
                }
                return nameWithoutExt.substring(5); // Remove "VLog_" prefix
            }
            return fileName.substring(0, fileName.lastIndexOf('.'));
        }

        /**
         * Format timestamp for display
         */
        private String formatDate(long timestamp) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd", Locale.getDefault());
            return sdf.format(new Date(timestamp));
        }

        /**
         * Generate thumbnail from video file
         * Case Study: Video processing for UI display
         */
        private void generateThumbnail(String videoPath) {
            MediaMetadataRetriever retriever = new MediaMetadataRetriever();
            try {
                retriever.setDataSource(videoPath);
                
                // Get thumbnail from video at 1 second mark
                Bitmap thumbnail = retriever.getFrameAtTime(1000000, // 1 second in microseconds
                        MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
                
                if (thumbnail != null) {
                    ivThumbnail.setImageBitmap(thumbnail);
                } else {
                    // Set default video icon if thumbnail generation fails
                    ivThumbnail.setImageResource(R.drawable.ic_video_placeholder);
                }

            } catch (Exception e) {
                // Set default video icon on error
                ivThumbnail.setImageResource(R.drawable.ic_video_placeholder);
            } finally {
                try {
                    retriever.release();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Update video list and refresh adapter
     */
    public void updateVideos(List<VLogVideo> newVideos) {
        this.videos = newVideos;
        notifyDataSetChanged();
    }

    /**
     * Add new video to the list
     */
    public void addVideo(VLogVideo video) {
        videos.add(0, video); // Add to beginning of list
        notifyItemInserted(0);
    }

    /**
     * Remove video from the list
     */
    public void removeVideo(VLogVideo video) {
        int position = videos.indexOf(video);
        if (position != -1) {
            videos.remove(position);
            notifyItemRemoved(position);
        }
    }
}