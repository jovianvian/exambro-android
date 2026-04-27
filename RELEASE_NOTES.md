# SPH Exam Browser - Release Notes

## v0.2.0-beta (2026-04-24)

### Android
- Integrasi Retrofit/Moshi ke kontrak Laravel `/api/...` sudah aktif.
- Remote repository production-ready ditambahkan (auth, config, exam, violations, admin).
- Fallback fake repository tetap tersedia untuk development dan kondisi offline/error jaringan.
- Error handling remote dirapikan:
  - parsing backend error message
  - logging error per repository
  - fallback strategy konsisten untuk network/server issue.
- State UI distabilkan:
  - Student home: loading/error/empty lebih konsisten
  - Admin monitoring dan exam flow tetap kompatibel.

### Backend (Laravel)
- Response error distandarkan melalui `ApiResponse::error` dengan envelope konsisten.
- Global API exception handling dirapikan (`validation/auth/forbidden/not found/internal`).
- Logging backend ditambahkan pada flow utama:
  - admin login
  - verify entry/exit code
  - start/end session
  - violation log
  - update exam code.

### Stabilization
- Android build verified: `:app:assembleDebug` berhasil.
- PHP syntax check untuk file backend yang diubah: lolos.
- Dokumentasi environment, testing checklist, dan production readiness diperbarui.

### Known Limitations
- Endpoint baca plain exam entry/exit code belum tersedia di backend (hanya update/verify).
- SSL pinning belum diaktifkan (masuk roadmap hardening).
- Retry/backoff background worker violation sync masih basic (queue lokal sudah tersedia).
