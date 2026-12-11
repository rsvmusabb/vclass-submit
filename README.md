# V-Class Submit

[![Lisensi MIT](https://img.shields.io/github/license/rsvmusabb/vclass-submit)](LICENSE)
[![Stars](https://img.shields.io/github/stars/rsvmusabb/vclass-submit)](https://github.com/rsvmusabb/vclass-submit/stargazers)
[![Forks](https://img.shields.io/github/forks/rsvmusabb/vclass-submit)](https://github.com/rsvmusabb/vclass-submit/network/members)

<p align="center">
  <b>Moodle assignment submission library for Android</b><br/>
  Kotlin + Jetpack Compose + Retrofit. File upload, draft save, and grading submission.
</p>

<p align="center">
  Built for Android apps that need to submit assignments to Moodle without rewriting the web service integration from scratch. One ViewModel covers the full flow, from picking a file to a final graded submission.
</p>

---

## Features

- **File Upload**: Upload assignment files via Moodle `webservice/upload.php`
- **Draft Submission**: Save submission drafts with file attachments
- **Final Submission**: Submit for grading with confirmation
- **Resubmit**: Overwrite existing submissions when permitted
- **Periodic Refresh**: Auto refresh status every 10 seconds
- **Revert to Draft**: Revert submitted assignments when the server allows it

---

## Architecture

```
AssignmentDetailScreen (UI)
        |
   VClassViewModel (StateFlow + Coroutines)
        |
   MoodleRepository (business logic)
        |
   MoodleApiService (Retrofit interface)
        |
   Moodle Web Services (REST API)
```

## Tech Stack

| Component    | Technology                          |
|--------------|-------------------------------------|
| Language     | Kotlin                              |
| UI           | Jetpack Compose + Material 3        |
| Networking   | Retrofit 2 + OkHttp + Gson          |
| Architecture | MVVM + Repository Pattern           |
| Async        | Kotlin Coroutines + StateFlow       |

---

## Project Structure

```
vclass-submit/
├── src/main/java/com/vclass/app/
│   ├── data/api/
│   │   ├── MoodleApiService.kt       # Retrofit API interface
│   │   └── RetrofitClient.kt         # Retrofit client setup
│   ├── data/model/
│   │   └── Models.kt                 # Data classes
│   ├── data/repository/
│   │   └── MoodleRepository.kt       # Repository layer
│   ├── viewmodel/
│   │   └── VClassViewModel.kt        # ViewModel
│   └── ui/screens/
│       └── AssignmentDetailScreen.kt # UI composable
├── docs/
│   └── CONFIGURATION.md              # Moodle setup guide
├── LICENSE
└── README.md
```

---

## Getting Started

### Prerequisites

- Android Studio Arctic Fox+
- Android SDK 21+
- Kotlin 1.5+
- Moodle Web Services enabled on your LMS server

### Gradle Dependencies

```groovy
dependencies {
    implementation 'com.squareup.retrofit2:retrofit:2.9.0'
    implementation 'com.squareup.retrofit2:converter-gson:2.9.0'
    implementation 'com.squareup.okhttp3:logging-interceptor:4.12.0'

    implementation platform('androidx.compose:compose-bom:2024.02.00')
    implementation 'androidx.compose.material3:material3'
    implementation 'androidx.activity:activity-compose:1.8.2'
    implementation 'androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0'
}
```

### AndroidManifest.xml

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
```

### Configuration

Copy source files into your project, then configure:

| Parameter  | File               | Description            |
|------------|--------------------|------------------------|
| `BASE_URL` | `RetrofitClient.kt` | Your Moodle site URL   |
| `token`    | `MoodleRepository.kt` | Moodle WS token     |
| `userId`   | `MoodleRepository.kt` | Your Moodle user ID |

> **Security**: Never hardcode credentials in production. Use `BuildConfig` fields or a credential manager.

See [docs/CONFIGURATION.md](docs/CONFIGURATION.md) for Moodle web service setup.

---

## Submission Flow

```
Select file → uploadFile() → itemid
           → saveSubmission(assignmentId, itemid) → draft
           → submitForGrading(assignmentId) → final
           → selectAssignment() → refresh
```

## Resubmit Flow

```
Tap "Re-submit (no new file)"
           → submitForGrading(assignmentId)
           → selectAssignment() → refresh
```

## API Reference

| Function                         | Description                     |
|----------------------------------|---------------------------------|
| `getSubmissionStatus`            | Check submission state          |
| `uploadFile`                     | Upload file to draft area       |
| `saveSubmission`                 | Save draft with file            |
| `submitForGrading`               | Finalize for grading            |
| `revertSubmissionToDraft`        | Revert to draft (optional)      |

## License

[MIT License](LICENSE)
