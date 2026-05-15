# WeatherSnap

WeatherSnap is a professional Android application designed for field weather reporting. Users can search for city weather, capture live camera evidence, and save detailed reports locally.

## Setup Instructions
1. **Clone the repository.**
2. **Open in Android Studio** (Ladybug or newer recommended).
3. **Sync Gradle** and ensure all dependencies are downloaded.
4. **Run on a physical device** for the best CameraX experience.
5. **Grant Camera permissions** when prompted to enable the report capture feature.

## Architecture Overview
The project follows **Clean Architecture** with a strict **MVVM (Model-View-ViewModel)** pattern.

- **UI Layer**: Jetpack Compose with Material 3. Edge-to-edge handling ensures a premium feel.
- **ViewModel Layer**: Uses `StateFlow` for reactive UI updates and `SavedStateHandle` for robust process death recovery.
- **Data Layer**: 
  - **Repository Pattern**: Centralizes data access from API and Local DB.
  - **Retrofit**: Interfaces with Open-Meteo Geocoding and Forecast APIs.
  - **Room Database**: Persists weather reports locally.
- **Dependency Injection**: Powered by **Hilt** for modular and testable code.

## Lifecycle & State Recovery
To satisfy the "Developer Judgment" requirement, the app implements a robust recovery mechanism:
- **Shared ViewModel**: `ReportViewModel` maintains the state of a "Draft Report" across screen transitions.
- **SavedStateHandle**: All draft data (Weather Snapshot, Notes, Image URI) is persisted in the `SavedStateHandle`. This allows the app to recover an in-progress report even if the process is killed by the system or the device is rotated.
- **Snapshot Preservation**: Once a weather snapshot is selected, it is locked into the draft. No background re-fetches occur, preserving the exact data point the user intended to report.

## Image Handling & Compression
- **Custom Camera**: Built using **CameraX**, offering a seamless integrated experience without relying on external camera apps.
- **EXIF Handling**: Properly detects and corrects image rotation based on device orientation metadata.
- **Compression**: Images are processed using JPEG compression (50% quality) to balance visual evidence with storage efficiency.
- **File Lifecycle**: 
  - **Temporary**: Images are initially captured to `cacheDir`.
  - **Permanent**: Upon saving a report, the image is moved to `filesDir` for long-term persistence.
  - **Cleanup**: Temporary files are cleared automatically if a capture is retaken or the app process is finished.

## Libraries Used
- **Jetpack Compose**: Modern UI toolkit.
- **Hilt**: Dependency injection.
- **Room**: SQLite object mapping.
- **CameraX**: Camera lifecycle-aware library.
- **Retrofit & OkHttp**: Networking and logging.
- **Coil**: Asynchronous image loading.
- **Kotlin Coroutines**: Asynchronous programming and threading.
- **ExifInterface**: Image metadata processing.

## Final Submission Checklist
- [x] MVVM Architecture implemented.
- [x] Jetpack Compose UI with Material 3.
- [x] Retrofit integration with Open-Meteo.
- [x] Room Database for report persistence.
- [x] Custom CameraX implementation (No Intent).
- [x] Image compression and size display.
- [x] Draft recovery (Process Death/Rotation).
- [x] Responsive layout for various screen sizes.
- [x] Permission handling for Camera.
- [x] Clean temporary file management.
