# Configuration Guide

## Moodle Web Service Setup

### 1. Enable Web Services

1. Go to **Site administration > Advanced features**
2. Enable **Web services**
3. Go to **Site administration > Mobile web services** and enable mobile service

### 2. Create a Token

1. Go to **Site administration > Users > Permissions > Manage tokens**
2. Click **Add**
3. Select a **user** and the **Moodle Mobile** service
4. Save and copy the generated token

### 3. Required Capabilities

- `mod/assign:view` — View assignments
- `mod/assign:submit` — Submit assignments
- `webservice/rest:use` — Use REST protocol

### 4. Verify Web Service Functions

| Function | Purpose |
|----------|---------|
| `mod_assign_get_submission_status` | Check submission state |
| `mod_assign_save_submission` | Save draft with file |
| `mod_assign_submit_for_grading` | Finalize submission |
| `mod_assign_revert_submissions_to_draft` | Revert to draft (optional) |

## Android Configuration

### RetrofitClient.kt
```kotlin
private const val BASE_URL = "https://your-lms.edu/"
```

### MoodleRepository.kt
```kotlin
private val token = "your-generated-token-here"
private val userId = 1234
```

### AndroidManifest.xml
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
```

## Security Best Practices

1. Never hardcode credentials in source code
2. Use `BuildConfig` fields or environment variables for production
3. Use HTTPS for all requests
4. Restrict web service permissions to minimum required
5. Rotate tokens periodically
6. Keep HTTP logging off in production builds; the token is sent as a query parameter, so body-level logging would expose it and uploaded file contents in logcat

