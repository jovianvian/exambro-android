# SPH Exam Browser Testing Checklist

Tanggal referensi checklist: 2026-04-24.

## Scope
Checklist ini dipakai untuk regression test Android <-> Laravel sebelum release kandidat.

## Prasyarat
- Backend Laravel aktif di base URL yang dipakai Android.
- Migration + seed sudah dijalankan.
- Android build debug/release berhasil.
- `useFakeBackend=false` untuk test integrasi nyata.

## Functional Checklist
1. Admin login
- [ ] Input kredensial admin valid -> login sukses, masuk dashboard.
- [ ] Input password salah -> tampil error message yang jelas.
- [ ] Token tersimpan dan dipakai untuk endpoint protected.

2. Student buka Moodle
- [ ] Student dapat membuka Moodle base URL di WebView.
- [ ] Loading progress tampil saat halaman proses load.
- [ ] Error state tampil saat jaringan/backend tidak tersedia.

3. Whitelist domain
- [ ] URL domain whitelist diizinkan.
- [ ] URL domain di luar whitelist diblok (tidak dilempar ke browser eksternal).
- [ ] Attempt forbidden URL tercatat sebagai violation.

4. Entry code
- [ ] Saat URL exam terdeteksi, dialog entry code muncul.
- [ ] Kode benar -> exam mode aktif.
- [ ] Kode salah -> tetap tertahan, violation `ENTRY_CODE_FAILED` tercatat.

5. Exit code
- [ ] Saat exit dari exam mode, dialog exit code muncul.
- [ ] Kode benar -> session ditutup, exam mode nonaktif.
- [ ] Kode salah -> tetap di exam mode, violation `EXIT_CODE_FAILED` tercatat.

6. Violation logging
- [ ] `FORBIDDEN_URL_ATTEMPT` tercatat saat domain terlarang diakses.
- [ ] `APP_BACKGROUND` / `APP_MINIMIZED` tercatat saat app meninggalkan foreground di exam mode.
- [ ] `NETWORK_LOST` tercatat saat koneksi terputus.
- [ ] Saat offline, log masuk queue lokal lalu tersync saat online.

7. Admin dashboard
- [ ] Summary cards tampil (active exams, active students, violations today).
- [ ] Daftar violation terbaru tampil.
- [ ] Empty state tampil bila data kosong.
- [ ] Error state tampil bila API gagal.

8. Update exam code
- [ ] Update entry code via admin berhasil.
- [ ] Update exit code via admin berhasil.
- [ ] Backend log update tercatat.

9. Restore exam session
- [ ] Saat app force close saat exam aktif, reopen app mengembalikan state exam mode.
- [ ] Tombol "Lanjut Ujian Aktif" muncul jika session tersimpan.

## Non-Functional Smoke
- [ ] Android `assembleDebug` sukses.
- [ ] Endpoint API error selalu mengikuti envelope (`success/message/data/errors/meta`).
- [ ] Tidak ada crash saat backend timeout / 5xx.
- [ ] Log utama tersedia untuk troubleshooting (Android logcat + Laravel log).
