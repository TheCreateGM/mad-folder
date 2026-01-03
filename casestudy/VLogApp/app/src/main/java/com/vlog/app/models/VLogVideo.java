package com.vlog.app.models;

/**
 * VLogVideo - Model class representing a V-Log video entry
 * 
 * This class encapsulates all metadata for a V-Log video file
 * including technical specifications for case study analysis (3.4.1)
 */
public class VLogVideo {
    
    private String filePath;
    private String fileName;
    private long fileSize; // in bytes
    private long dateCreated; // timestamp
    private long duration; // in milliseconds
    private int width; // video width in pixels
    private int height; // video height in pixels
    private int bitrate; // in bps
    private String title; // user-defined title
    private String description; // user-defined description
    private String thumbnailPath; // path to video thumbnail

    // Default constructor
    public VLogVideo() {}

    // Constructor with basic info
    public VLogVideo(String filePath, String fileName, long fileSize, long dateCreated) {
        this.filePath = filePath;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.dateCreated = dateCreated;
    }

    // Getters and Setters
    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public long getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(long dateCreated) {
        this.dateCreated = dateCreated;
    }

    public long getDuration() {
        return duration;
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public int getBitrate() {
        return bitrate;
    }

    public void setBitrate(int bitrate) {
        this.bitrate = bitrate;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getThumbnailPath() {
        return thumbnailPath;
    }

    public void setThumbnailPath(String thumbnailPath) {
        this.thumbnailPath = thumbnailPath;
    }

    // Utility methods
    public String getResolution() {
        return width + "x" + height;
    }

    public String getFormattedDuration() {
        long seconds = duration / 1000;
        long minutes = seconds / 60;
        return String.format("%d:%02d", minutes, seconds % 60);
    }

    public String getFormattedFileSize() {
        if (fileSize < 1024) {
            return fileSize + " B";
        } else if (fileSize < 1024 * 1024) {
            return String.format("%.1f KB", fileSize / 1024.0);
        } else if (fileSize < 1024 * 1024 * 1024) {
            return String.format("%.1f MB", fileSize / (1024.0 * 1024.0));
        } else {
            return String.format("%.1f GB", fileSize / (1024.0 * 1024.0 * 1024.0));
        }
    }

    @Override
    public String toString() {
        return "VLogVideo{" +
                "fileName='" + fileName + '\'' +
                ", fileSize=" + fileSize +
                ", duration=" + duration +
                ", resolution=" + getResolution() +
                ", bitrate=" + bitrate +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        VLogVideo vLogVideo = (VLogVideo) o;

        return filePath != null ? filePath.equals(vLogVideo.filePath) : vLogVideo.filePath == null;
    }

    @Override
    public int hashCode() {
        return filePath != null ? filePath.hashCode() : 0;
    }
}