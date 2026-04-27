# SPH Exam Browser API Contract (Android ↔ Laravel)

Base URL:
- Local: `http://127.0.0.1:8000/api`

Auth:
- Gunakan `Authorization: Bearer <token>` untuk endpoint protected.

Response envelope konsisten:
```json
{
  "success": true,
  "message": "Human readable message",
  "data": {},
  "meta": {}
}
```

Error envelope:
```json
{
  "success": false,
  "message": "Validation failed.",
  "data": null,
  "errors": {
    "field_name": ["error message"]
  }
}
```

## 1) Admin Login
`POST /admin/login`

Request fields:
- `email` (required, string, email)
- `password` (required, string)
- `device_name` (optional, string)

Request sample:
```json
{
  "email": "superadmin@sph.local",
  "password": "admin123",
  "device_name": "admin-tablet-01"
}
```

Success sample:
```json
{
  "success": true,
  "message": "Admin login successful.",
  "data": {
    "token": "1|qwerty...",
    "token_type": "Bearer",
    "admin": {
      "id": 1,
      "uuid": "1a2b3c4d-....",
      "name": "Super Admin SPH",
      "email": "superadmin@sph.local",
      "role": "admin"
    }
  },
  "meta": {}
}
```

## 2) Dashboard Summary
`GET /admin/dashboard` (auth admin)

Success sample:
```json
{
  "success": true,
  "message": "Admin dashboard summary fetched.",
  "data": {
    "active_exams": 2,
    "active_students": 24,
    "active_sessions": 24,
    "violations_today": 7
  },
  "meta": {}
}
```

## 3) Get Whitelist Domains
`GET /config/whitelist-domains`

Success sample:
```json
{
  "success": true,
  "message": "Whitelist domains fetched.",
  "data": {
    "whitelist_domains": [
      {
        "id": 1,
        "uuid": "....",
        "domain": "moodle.sph.ac.id",
        "notes": "Primary Moodle domain"
      }
    ]
  },
  "meta": {}
}
```

## 4) Get Exam URL Patterns
`GET /config/exam-url-patterns`

Success sample:
```json
{
  "success": true,
  "message": "Exam URL patterns fetched.",
  "data": {
    "exam_url_patterns": [
      {
        "id": 1,
        "uuid": "....",
        "name": "Quiz Attempt",
        "pattern": ".*/mod/quiz/attempt.php.*",
        "is_regex": true,
        "is_exam_entry_point": true,
        "description": "Moodle quiz attempt page"
      }
    ]
  },
  "meta": {}
}
```

## 5) Verify Entry Code
`POST /exams/verify-entry-code` (auth)

Request fields:
- `exam_id` (required, integer)
- `code` (required, string)

Request sample:
```json
{
  "exam_id": 1,
  "code": "aaa"
}
```

Success sample:
```json
{
  "success": true,
  "message": "Entry code is valid.",
  "data": {
    "exam_id": 1,
    "is_valid": true
  },
  "meta": {}
}
```

## 6) Verify Exit Code
`POST /exams/verify-exit-code` (auth)

Request fields:
- `exam_session_id` (required, integer)
- `code` (required, string)

Request sample:
```json
{
  "exam_session_id": 10,
  "code": "bbb"
}
```

Success sample:
```json
{
  "success": true,
  "message": "Exit code is valid.",
  "data": {
    "exam_session_id": 10,
    "is_valid": true
  },
  "meta": {}
}
```

## 7) Start Session
`POST /exams/start-session` (auth)

Request fields:
- `exam_id` (required, integer)
- `student_id` (required, integer)
- `device_id` (optional, string)
- `device_model` (optional, string)
- `app_version` (optional, string)

Request sample:
```json
{
  "exam_id": 1,
  "student_id": 2,
  "device_id": "TAB-SPH-001",
  "device_model": "Samsung Galaxy Tab A9",
  "app_version": "1.0.0"
}
```

Success sample:
```json
{
  "success": true,
  "message": "Exam session started.",
  "data": {
    "id": 10,
    "session_uuid": "....",
    "exam_id": 1,
    "course_id": 1,
    "student_id": 2,
    "status": "active",
    "started_at": "2026-04-24T08:30:00.000000Z"
  },
  "meta": {}
}
```

## 8) End Session
`POST /exams/end-session` (auth)

Request fields:
- `exam_session_id` (required, integer)

Request sample:
```json
{
  "exam_session_id": 10
}
```

Success sample:
```json
{
  "success": true,
  "message": "Exam session ended.",
  "data": {
    "id": 10,
    "status": "completed",
    "ended_at": "2026-04-24T10:00:00.000000Z"
  },
  "meta": {}
}
```

## 9) Log Violation
`POST /violations/log` (auth)

Request fields:
- `exam_session_id` (required, integer)
- `exam_id` (required, integer)
- `student_id` (required, integer)
- `event_type` (required, string)
- `severity` (required, enum: `low|medium|high`)
- `metadata` (optional, object)
- `occurred_at` (optional, datetime ISO8601)

Request sample:
```json
{
  "exam_session_id": 10,
  "exam_id": 1,
  "student_id": 2,
  "event_type": "FORBIDDEN_URL_ATTEMPT",
  "severity": "high",
  "metadata": {
    "current_url": "https://google.com",
    "message": "Attempted to leave moodle domain"
  },
  "occurred_at": "2026-04-24T08:45:12Z"
}
```

Success sample:
```json
{
  "success": true,
  "message": "Violation log stored.",
  "data": {
    "id": 77,
    "exam_session_id": 10,
    "exam_id": 1,
    "course_id": 1,
    "student_id": 2,
    "event_type": "FORBIDDEN_URL_ATTEMPT",
    "severity": "high"
  },
  "meta": {}
}
```

## 10) Get Violations (Admin)
`GET /admin/violations` (auth admin)

Query params:
- `event_type` (optional)
- `severity` (optional)
- `exam_id` (optional)
- `student_id` (optional)
- `date_from` (optional, date)
- `date_to` (optional, date)
- `per_page` (optional, int)

Success sample:
```json
{
  "success": true,
  "message": "Admin violation list fetched.",
  "data": [
    {
      "id": 77,
      "event_type": "FORBIDDEN_URL_ATTEMPT",
      "severity": "high",
      "occurred_at": "2026-04-24T08:45:12.000000Z",
      "exam": { "id": 1, "name": "Algebra Mid Exam" },
      "student": { "id": 2, "name": "Nadya Putri Arunika", "student_identifier": "SPH-A-001" }
    }
  ],
  "meta": {
    "current_page": 1,
    "last_page": 1,
    "per_page": 30,
    "total": 1
  }
}
```

## 11) Update Exam Entry Code
`PATCH /admin/exams/{id}/entry-code` (auth admin)

Path params:
- `id` (required, exam id)

Request fields:
- `entry_code` (required, string)

Request sample:
```json
{
  "entry_code": "NEWENTRY123"
}
```

Success sample:
```json
{
  "success": true,
  "message": "Exam entry code updated.",
  "data": {
    "id": 1,
    "name": "Algebra Mid Exam",
    "updated_by": 1
  },
  "meta": {}
}
```

## 12) Update Exam Exit Code
`PATCH /admin/exams/{id}/exit-code` (auth admin)

Path params:
- `id` (required, exam id)

Request fields:
- `exit_code` (required, string)

Request sample:
```json
{
  "exit_code": "NEWEXIT123"
}
```

Success sample:
```json
{
  "success": true,
  "message": "Exam exit code updated.",
  "data": {
    "id": 1,
    "name": "Algebra Mid Exam",
    "updated_by": 1
  },
  "meta": {}
}
```

---

## Android Integration Notes (Direct Mapping)

Agar Android bisa mapping langsung dari response Laravel:
1. Gunakan envelope:
   - `success: Boolean`
   - `message: String`
   - `data: T?`
   - `meta: Map<String, Any>?`
   - `errors: Map<String, List<String>>?` (saat gagal)
2. Field backend dominan `snake_case`; Android DTO disarankan:
   - pakai Moshi `@Json(name = "snake_case")`
   - atau rename field DTO ke snake_case.
3. Untuk list ber-pagination, baca `meta` untuk pagination state.
4. Untuk endpoint config:
   - `whitelist_domains` -> list `WhitelistDomainDto`
   - `exam_url_patterns` -> list `UrlPatternConfigDto`
5. `event_type` dan `severity` gunakan enum di Android untuk type safety.

Contoh DTO envelope (Kotlin):
```kotlin
data class ApiEnvelope<T>(
  val success: Boolean,
  val message: String,
  val data: T?,
  val meta: Map<String, Any>? = null,
  val errors: Map<String, List<String>>? = null
)
```
