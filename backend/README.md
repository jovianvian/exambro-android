# SPH Exam Browser Backend (Laravel API)

Backend API untuk sistem Android `SPH Exam Browser` dengan kontrak `/api/...` dan fallback endpoint legacy `/api/v1/...`.

## Stack
- Laravel 12
- PHP 8.2+
- MySQL
- Laravel Sanctum (token auth)
- REST API

## Struktur Proyek Backend
- `app/Http/Controllers/Api`
- `app/Http/Requests/Api`
- `app/Services`
- `app/Models`
- `app/Support/ApiResponse.php`
- `routes/api.php`
- `database/migrations`
- `database/seeders`

## Setup Environment MySQL
`.env` contoh:
```env
DB_CONNECTION=mysql
DB_HOST=127.0.0.1
DB_PORT=3306
DB_DATABASE=sph_exam_browser
DB_USERNAME=root
DB_PASSWORD=
```

Langkah setup:
1. `cp .env.example .env`
2. Sesuaikan kredensial database.
3. `composer install`
4. `php artisan key:generate`
5. `php artisan migrate --seed`
6. `php artisan serve`

## Auth Setup
- Login admin: `POST /api/admin/login`
- Route protected: `auth:sanctum`
- Admin-only: middleware `role:admin`

## Endpoint Contract (Primary)
1. `POST /api/admin/login`
2. `GET /api/admin/dashboard`
3. `GET /api/config/whitelist-domains`
4. `GET /api/config/exam-url-patterns`
5. `POST /api/exams/verify-entry-code`
6. `POST /api/exams/verify-exit-code`
7. `POST /api/exams/start-session`
8. `POST /api/exams/end-session`
9. `POST /api/violations/log`
10. `GET /api/admin/violations`
11. `PATCH /api/admin/exams/{id}/entry-code`
12. `PATCH /api/admin/exams/{id}/exit-code`

Dokumen kontrak detail:
- [API_CONTRACT_ANDROID.md](/C:/Users/jovia/androidstudio/exambro-android/backend/docs/API_CONTRACT_ANDROID.md)

## Response Envelope
Success:
```json
{
  "success": true,
  "message": "Human readable message",
  "data": {},
  "meta": {}
}
```

Error:
```json
{
  "success": false,
  "message": "Error message",
  "data": null,
  "errors": {},
  "meta": {}
}
```

## Error Handling & Logging Stabilization
- Global API exception handling diseragamkan di `bootstrap/app.php`:
  - validation (422)
  - unauthenticated (401)
  - forbidden (403)
  - not found (404)
  - internal error (500)
- Logging ditambahkan pada flow kritis:
  - admin login sukses/gagal
  - verify entry/exit code
  - start/end session
  - violation logging/list
  - update exam entry/exit code

## Validation Status
- Syntax check file backend yang diubah: lolos (`php -l`).

## Production Readiness Notes
1. HTTPS only di production.
2. Jangan hardcode secret/token.
3. Gunakan `APP_DEBUG=false` di production.
4. Siapkan queue worker untuk retry/sync violation pada skala besar.
5. Siapkan rate limiting untuk endpoint auth dan endpoint kritis.
6. Sinkronkan hardening dengan Android (SSL pinning roadmap).

## Testing & Release
- Checklist testing E2E: [TESTING_CHECKLIST.md](/C:/Users/jovia/androidstudio/exambro-android/docs/TESTING_CHECKLIST.md)
- Release notes: [RELEASE_NOTES.md](/C:/Users/jovia/androidstudio/exambro-android/RELEASE_NOTES.md)

## TODO Integrasi Production
1. Endpoint refresh/revoke token admin.
2. Policy authorization yang lebih granular.
3. API Resource/versioned contract untuk stabilitas mapping.
4. Audit trail tambahan (IP/user-agent/device fingerprint hash).
5. Feature tests untuk auth, session lifecycle, violation filters, exam code management.
6. OpenAPI/Swagger spec final.
