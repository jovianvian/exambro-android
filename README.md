# SPH Exam Browser (Android)

Fondasi aplikasi Android production-ready untuk sistem `SPH Exam Browser`.

## Stack
- Kotlin
- Jetpack Compose
- Material 3
- Hilt
- Navigation Compose
- Retrofit + OkHttp
- DataStore
- Room
- MVVM-ready package layout

## Package Structure
`com.sph.exambrowser`
- `app`
- `core`
- `data`
- `domain`
- `feature_auth`
- `feature_student`
- `feature_exam`
- `feature_admin`
- `feature_settings`
- `ui.theme`

## Placeholder Screens
- SplashScreen
- RoleSelectionScreen
- StudentHomeScreen
- AdminLoginScreen
- AdminDashboardScreen
- ExamBrowserScreen

## Build
1. Buka folder `android` di Android Studio.
2. Tunggu Gradle Sync selesai.
3. Pastikan JDK 17 aktif di Android Studio.
4. Run app.

## Catatan
- Fondasi ini sengaja fokus ke arsitektur dan dependency setup.
- Logic berat (WebView exam lock, anti-cheat event pipeline, repository implementation) masuk stage berikutnya.

