# SPH Exam Browser (Android)

Aplikasi Android untuk exam browser Moodle sekolah dengan mode ujian terbatas, logging pelanggaran, dan panel monitoring admin berbasis arsitektur modular.

## Deskripsi Proyek
`SPH Exam Browser` adalah aplikasi Android untuk dua role:
- `Student`: login Moodle via WebView internal, masuk ujian dengan kode masuk, keluar ujian dengan kode keluar, serta pembatasan akses URL.
- `Super Admin / Petugas`: monitoring ujian aktif, log pelanggaran, dan manajemen kode ujian.

Project mendukung dua mode data source:
- `Real Laravel API` (default)
- `Fake repository` untuk development/offline fallback

## Tech Stack
- Kotlin
- Jetpack Compose + Material 3
- MVVM + StateFlow
- Hilt (Dependency Injection)
- Navigation Compose
- Retrofit + OkHttp + Moshi
- DataStore (session/app state)
- Room (offline queue untuk violation log)

## Struktur Folder
Root Android module: `app/src/main/java/com/sph/exambrowser`

- `app`
  - `MainActivity` dan root navigation
- `core`
  - `designsystem`: reusable UI components
  - `security`: helper exam mode window policy (`FLAG_SECURE`, immersive)
  - `network`: network monitor
  - `config`: default mock constants
- `domain`
  - `model`: domain models
  - `repository`: repository contracts
- `data`
  - `repository/fake`: fake implementations
  - `remote/api`: Retrofit API placeholders (Laravel-ready)
  - `local/datastore`: session/config persistence
  - `local/room`: offline violation queue
  - `di`: Hilt modules
  - `mock`: realistic dummy data
- `feature_auth`
  - splash, role selection, admin login
- `feature_student`
  - student home + state/viewmodel
- `feature_exam`
  - secure WebView browser, exam mode manager, violation logger
- `feature_admin`
  - admin dashboard, violation list/detail, exam code management, monitoring viewmodel
- `ui/theme`
  - app theme, typography, colors, shapes

## Environment Setup
Konfigurasi backend dilakukan lewat Gradle properties:
- `backendBaseUrl` (default `http://10.0.2.2:8000/api/`)
- `useFakeBackend` (default `false`)

Contoh:
- Real backend emulator:
  - `.\gradlew.bat :app:assembleDebug -PbackendBaseUrl=http://10.0.2.2:8000/api/ -PuseFakeBackend=false`
- Paksa fake mode:
  - `.\gradlew.bat :app:assembleDebug -PuseFakeBackend=true`

Catatan:
- Untuk device fisik, ganti `10.0.2.2` ke IP LAN mesin Laravel (contoh `http://192.168.1.10:8000/api/`).
- Endpoint protected menggunakan token Bearer dari login admin (`/api/admin/login`).

## Cara Build
1. Buka folder project ini di Android Studio: `C:\Users\jovia\androidstudio\exambro-android`
2. Pastikan:
   - Android SDK terpasang
   - JDK 17 aktif
3. Sync Gradle.
4. Jalankan:
   - via Android Studio: Run app
   - atau terminal: `.\gradlew.bat :app:assembleDebug`

## Cara Menjalankan
1. Launch aplikasi.
2. Pilih role:
   - Student -> masuk portal student / exam browser
   - Super Admin -> login mock -> dashboard monitoring
3. Untuk mode ujian student:
   - URL exam terdeteksi -> wajib input kode masuk
   - keluar ujian -> wajib input kode keluar

## Fake Backend
Jika `useFakeBackend=true`, data berasal dari:
- `data/mock/MockData.kt`
- fake repository di `data/repository/fake`

Cakupan mock:
- daftar course/exam
- exam code config
- dashboard summary
- active student sessions
- violation logs
- app config (whitelist domain + URL patterns)

## Integrasi Laravel API
Kontrak endpoint Android sudah diimplementasikan di:
- `data/remote/api/LaravelApis.kt`
- `data/remote/api/ApiModels.kt`
- `data/remote/api/ApiMappers.kt`

Repository production-ready ada di:
- `data/repository/remote/LaravelAuthRepository.kt`
- `data/repository/remote/LaravelAdminRepository.kt`
- `data/repository/remote/LaravelConfigRepository.kt`
- `data/repository/remote/LaravelExamRepository.kt`
- `data/repository/remote/LaravelViolationRepository.kt`

Fitur yang sudah terhubung endpoint Laravel:
1. Admin login
2. Dashboard summary
3. Whitelist domains
4. Exam URL patterns
5. Verify entry code
6. Verify exit code
7. Start/end exam session
8. Log violation
9. Fetch admin violations
10. Update exam entry/exit code

Fallback strategy:
1. `useFakeBackend=true` -> full fake mode.
2. `useFakeBackend=false` -> remote mode aktif.
3. Jika network error/server 5xx -> repository fallback ke fake/local cache untuk menjaga app tetap usable.

## Loading, Error, Empty State
State sudah diimplementasikan pada screen utama:
- Admin dashboard/list/detail/code management
- Student home
- Exam browser

Komponen reusable:
- `LoadingStateCard`
- `EmptyStateCard`
- `WarningCard`

Standarisasi final:
1. Semua repository remote melakukan parsing backend message + fallback strategy saat network/server issue.
2. StudentHome state sudah eksplisit `loading/error/empty`.
3. Logging error remote ditambahkan untuk mempermudah tracing issue integrasi.

## TODO Integrasi Production
1. Tambah token refresh/expiry handling production (auto logout saat token invalid).
2. Tambah endpoint admin untuk daftar exam code tanpa expose plain text code.
3. Sinkronisasi mapping ID student/exam dari flow real API student (hapus fallback ID default).
4. Tambah retry + exponential backoff untuk sync violation logs.
5. Tambah certificate pinning dan hardening OkHttp config.
6. Tambah observability (structured logs, crash reporting, trace id request).
7. Finalisasi exam timeout/session timeout policy dari backend.
8. Tambah test suite:
    - unit test ViewModel
    - repository test (fake & real)
    - UI test flow student/admin.

## Catatan Keamanan
- Aplikasi sudah menerapkan pembatasan ketat level app biasa (`FLAG_SECURE`, immersive mode, URL whitelist, back press guard, code gate).
- Tidak mengklaim bisa mengunci 100% tombol/gesture sistem di semua device personal.
- Arsitektur disiapkan untuk perluasan ke `lock task mode` / dedicated device policy.

## Production Readiness Notes
1. Gunakan backend HTTPS only di environment production.
2. Jangan hardcode secret/token/API key di source code atau Gradle file.
3. Aktifkan dan review konfigurasi R8/ProGuard untuk build release.
4. Siapkan SSL pinning di layer OkHttp untuk hardening tahap berikutnya.
5. Pertahankan queue/retry untuk violation log (Room queue + background sync policy).

## Testing & Release
- Checklist testing: [docs/TESTING_CHECKLIST.md](/C:/Users/jovia/androidstudio/exambro-android/docs/TESTING_CHECKLIST.md)
- Release notes awal: [RELEASE_NOTES.md](/C:/Users/jovia/androidstudio/exambro-android/RELEASE_NOTES.md)
- Roadmap post-MVP: [docs/ROADMAP_POST_MVP.md](/C:/Users/jovia/androidstudio/exambro-android/docs/ROADMAP_POST_MVP.md)

