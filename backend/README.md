# SPH Exam Browser API (Laravel)

Backend API untuk aplikasi Android `SPH Exam Browser`.

## Stack
- Laravel 12
- MySQL
- Sanctum token auth
- REST API (`/api/v1`)

## Fitur Stage 1 (sudah dibuat)
- Auth student/admin berbasis token.
- Manajemen ujian (admin): CRUD dasar + update kode masuk/keluar.
- Verifikasi kode masuk/keluar ujian (student).
- Session ujian aktif (resume saat app dibuka ulang).
- Logging pelanggaran selama ujian.
- Monitoring admin:
  - dashboard summary
  - daftar session aktif
  - daftar violation + filter
- Konfigurasi global aplikasi (whitelist domains/pattern).

## Setup Cepat
1. Copy env:
```bash
cp .env.example .env
```
2. Sesuaikan koneksi MySQL di `.env`.
3. Install dependency:
```bash
composer install
```
4. Generate key + migrate + seed:
```bash
php artisan key:generate
php artisan migrate:fresh --seed
```
5. Run server:
```bash
php artisan serve
```

## Akun Seed Default
- Admin:
  - email: `superadmin@sph.local`
  - password: `admin123`
- Student:
  - student_identifier: `SPH-A-001`
  - password: `1234`

## Endpoint Ringkas

### Auth
- `POST /api/v1/auth/student/login`
- `POST /api/v1/auth/admin/login`
- `GET /api/v1/auth/me`
- `POST /api/v1/auth/logout`

### Student
- `GET /api/v1/student/exams/active`
- `GET /api/v1/student/sessions/active`
- `POST /api/v1/student/exams/{exam}/entry-code/verify`
- `POST /api/v1/student/sessions/{session}/exit-code/verify`
- `POST /api/v1/student/sessions/{session}/violations`

### Admin
- `GET /api/v1/admin/dashboard/summary`
- `GET /api/v1/admin/sessions/active`
- `GET /api/v1/admin/violations`
- `GET /api/v1/admin/exams`
- `POST /api/v1/admin/exams`
- `PUT /api/v1/admin/exams/{exam}`
- `PUT /api/v1/admin/exams/{exam}/codes`
- `GET /api/v1/admin/config`
- `PUT /api/v1/admin/config`

## Catatan Keamanan
- Kode ujian disimpan hash (`entry_code_hash`, `exit_code_hash`).
- Token auth pakai Sanctum.
- Role guard pakai middleware `role:student` / `role:admin`.

## Next Stage
- Integrasi penuh Moodle API (sync course/quiz).
- Hardening audit trail (IP signature, anti-tamper hints).
- Web admin panel (opsional) di backend yang sama.
