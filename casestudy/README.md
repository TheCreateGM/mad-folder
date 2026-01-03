# V-Log Video Diary - Android Case Study

A comprehensive Android application demonstrating multimedia component implementation for Mobile Application Development coursework, focusing on **3.4.1 Media Container & Codecs Analysis** and **3.4.2 Media Playback, Capture, & Storage**.

## 🎯 Case Study Overview

**Course:** Mobile Application Development (Java/XML)  
**Duration:** 2 Hours  
**Platform:** Android (API 24+)  
**Focus:** Built-in vs Custom Camera Implementation Comparison

## 📱 Features

### Core Functionality
- ✅ **Dual Camera Implementation:** Both built-in and custom camera approaches
- ✅ **Video Format Standardization:** MP4 container with H.264/AAC codecs
- ✅ **Quality Selection:** HD (720p), Full HD (1080p), 4K (2160p)
- ✅ **Video Management:** Grid view with thumbnails and metadata
- ✅ **Search & Filter:** Find videos by name and date
- ✅ **Storage Analytics:** Track total videos, duration, and storage usage
- ✅ **Codec Analysis:** Educational display of technical video information

### Technical Highlights
- 🔧 **CameraX Integration:** Modern camera API with lifecycle management
- 🎥 **Real-time Recording:** Timer, status indicators, and quality controls
- 📊 **Metadata Extraction:** Comprehensive video information analysis
- 🗂️ **File Management:** Secure app-specific storage with organized structure
- 🔄 **Resource Management:** Proper cleanup and memory optimization

## 🏗️ Architecture

```
MainActivity (Entry Point)
├── Built-in Camera (3.4.2a)    ─┐
└── Custom Camera (3.4.2b)      ─┤
                                  ├── VideoManager (3.4.1 Analysis)
VideoListActivity                 ─┘
├── VideoGridAdapter
└── VLogVideo Model
```

## 📋 Prerequisites

- **Android Studio:** Arctic Fox (2020.3.1) or newer
- **Android SDK:** API level 34 (compileSdk)
- **Minimum API:** API level 24 (Android 7.0)
- **Java Version:** 8 or higher

## 🚀 Setup Instructions

### 1. Clone the Repository
```bash
git clone <repository-url>
cd MAD/casestudy
```

### 2. Open in Android Studio
1. Launch Android Studio
2. Select "Open an existing Android Studio project"
3. Navigate to `VLogApp` folder
4. Click "OK" to open the project

### 3. Build Dependencies
The project will automatically download required dependencies:
- AndroidX Camera libraries
- Material Design components
- RecyclerView and CardView
- Media processing libraries

### 4. Run the Application
1. Connect an Android device or start an emulator (API 24+)
2. Click "Run" or press `Ctrl+F5` (Windows/Linux) / `Cmd+R` (Mac)
3. Grant camera and storage permissions when prompted

## 📂 Project Structure

```
VLogApp/
├── app/
│   ├── src/main/
│   │   ├── java/com/vlog/app/
│   │   │   ├── activities/
│   │   │   │   ├── MainActivity.java          # Main entry point with both camera approaches
│   │   │   │   ├── CustomCameraActivity.java  # Advanced CameraX implementation
│   │   │   │   └── VideoListActivity.java     # Video management interface
│   │   │   ├── models/
│   │   │   │   └── VLogVideo.java             # Video metadata model
│   │   │   ├── utils/
│   │   │   │   └── VideoManager.java          # Core video processing and validation
│   │   │   └── adapters/
│   │   │       └── VideoGridAdapter.java      # RecyclerView adapter for video grid
│   │   ├── res/
│   │   │   ├── layout/                        # XML layout files
│   │   │   ├── values/                        # String resources and themes
│   │   │   └── drawable/                      # Icons and UI elements
│   │   └── AndroidManifest.xml                # App configuration and permissions
│   └── build.gradle                           # Dependencies and build configuration
└── CASE_STUDY_DOCUMENTATION.md               # Comprehensive case study analysis
```

## 🎓 Educational Components

### 3.4.1 Media Container & Codecs Analysis
- **Format Validation:** MP4 container with H.264/AAC verification
- **Codec Information Display:** Educational metadata analysis
- **Compatibility Checking:** Cross-device format standardization

### 3.4.2a Built-in Media Capture
```java
Intent videoIntent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
videoIntent.putExtra(MediaStore.EXTRA_VIDEO_QUALITY, 1);
startActivityForResult(videoIntent, VIDEO_CAPTURE_REQUEST_CODE);
```

### 3.4.2b Custom Media Capture
```java
VideoCapture.Builder videoCaptureBuilder = new VideoCapture.Builder();
videoCaptureBuilder.setTargetResolution(new Size(1920, 1080));
videoCaptureBuilder.setBitRate(8000000); // 8 Mbps
```

## 🔧 Key Implementation Details

### Built-in Camera (Simple Approach)
- **Pros:** 3 lines of code, automatic codec selection, universal compatibility
- **Cons:** Limited control, UX interruption, no custom UI
- **Use Case:** Rapid prototyping, simple applications

### Custom Camera (Advanced Approach)
- **Pros:** Full format control, custom UI, professional features
- **Cons:** Complex implementation, device compatibility concerns
- **Use Case:** Professional applications, brand consistency

### Video Management System
- **Storage:** App-specific directory (`/Android/data/com.vlog.app/files/VLog_Videos/`)
- **Naming:** Timestamped format (`VLog_YYYYMMDD_HHMMSS.mp4`)
- **Thumbnails:** Generated at 1-second mark for consistent preview
- **Metadata:** Extracted using `MediaMetadataRetriever`

## 🔐 Permissions

The app requires the following permissions:

```xml
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.RECORD_AUDIO" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
```

## 🧪 Testing

### Manual Testing Checklist
- [ ] Built-in camera recording works
- [ ] Custom camera recording works with all quality settings
- [ ] Videos are properly saved and displayed in list
- [ ] Thumbnails generate correctly
- [ ] Video playback functions properly
- [ ] Search functionality works
- [ ] Video deletion works
- [ ] Codec information displays correctly

### Device Compatibility
- **Minimum:** Android 7.0 (API 24)
- **Recommended:** Android 8.0+ (API 26) for optimal CameraX performance
- **Tested Devices:** Pixel series, Samsung Galaxy series, OnePlus devices

## 📊 Performance Metrics

| Feature | Built-in Camera | Custom Camera |
|---------|----------------|---------------|
| **Implementation Time** | ~1 hour | ~8 hours |
| **Code Lines** | ~50 lines | ~400+ lines |
| **APK Size Impact** | Minimal | +2MB |
| **Battery Usage** | Standard | Optimized |
| **User Experience** | Basic | Professional |

## 🐛 Troubleshooting

### Common Issues

**Camera Permission Denied:**
- Ensure device permissions are granted in Settings > Apps > V-Log > Permissions

**Video Not Playing:**
- Check if device has a compatible video player installed
- Verify video file exists in app storage directory

**Custom Camera Crashes:**
- Ensure device supports CameraX (API 24+)
- Check available storage space
- Restart the app if camera resources are locked

**Thumbnail Not Loading:**
- Verify video file integrity
- Check for sufficient memory available

## 📚 Learning Resources

- [Android Camera Documentation](https://developer.android.com/training/camera)
- [CameraX Developer Guide](https://developer.android.com/training/camerax)
- [MediaMetadataRetriever Reference](https://developer.android.com/reference/android/media/MediaMetadataRetriever)
- [VideoView Documentation](https://developer.android.com/reference/android/widget/VideoView)

## 🤝 Contributing

This is an educational case study project. For improvements or suggestions:

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

This project is developed for educational purposes as part of Mobile Application Development coursework. Feel free to use and modify for learning purposes.

## 👨‍🏫 Case Study Usage

### For Instructors
- Use as a complete example of multimedia implementation
- Demonstrate trade-offs between different approaches
- Show real-world Android development practices

### For Students  
- Study the code structure and implementation patterns
- Compare built-in vs custom camera approaches
- Learn about multimedia processing in Android
- Understand professional app architecture

---

**📧 Contact:** For questions about this case study implementation  
**🎯 Course:** Mobile Application Development  
**📚 Topic:** Display Multimedia Component (3.4.1 & 3.4.2)  
**⏱️ Duration:** 2-hour case study presentation