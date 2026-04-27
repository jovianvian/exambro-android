# SPH Exam Browser - Post-MVP Roadmap

Tanggal: 2026-04-24
Status saat ini: MVP selesai (Android + Laravel foundation, secure WebView flow, violation logging, admin monitoring dasar).

## 1) Enhancement List (Realistis)

### A. Lock Task Mode Support
- Tujuan: memperketat kontrol device selama ujian (kiosk mode Android resmi).
- Scope:
  - integrasi `DevicePolicyManager`
  - start/stop lock task saat exam mode
  - fallback behavior jika device tidak eligible
- Kompleksitas: High
- Dependensi: dedicated/institution-managed device policy.

### B. Dedicated Device Mode
- Tujuan: mode perangkat khusus ujian (school-owned tablet) dengan provisioning terkelola.
- Scope:
  - enrollment device owner
  - provisioning profile per sekolah/lab
  - pembatasan app whitelist tingkat OS
- Kompleksitas: High
- Dependensi: MDM/EMM policy + operasional IT sekolah.

### C. Realtime Monitoring
- Tujuan: dashboard admin near-real-time untuk sesi aktif dan violation feed.
- Scope:
  - backend event broadcasting (WebSocket/SSE)
  - Android uplink event lebih granular
  - admin panel live updates
- Kompleksitas: High
- Dependensi: infra realtime channel + scaling strategy.

### D. Push Notification Admin
- Tujuan: notifikasi cepat untuk violation severity tinggi atau incident khusus.
- Scope:
  - FCM/APNs integration
  - rules engine trigger notifikasi
  - in-app notification center admin
- Kompleksitas: Medium
- Dependensi: token lifecycle + anti-spam rule.

### E. Export Violation Report
- Tujuan: ekspor laporan pelanggaran untuk audit (PDF/CSV/Excel).
- Scope:
  - endpoint report generation
  - filter by exam/student/date
  - signed download URL
- Kompleksitas: Medium
- Dependensi: job queue + storage strategy.

### F. Role Petugas Tambahan
- Tujuan: granular role selain super admin (mis: invigilator/proctor/operator).
- Scope:
  - RBAC matrix detail
  - policy per endpoint/screen
  - audit trail action per role
- Kompleksitas: Medium
- Dependensi: refactor authorization layer.

### G. Exam Analytics
- Tujuan: insight integritas ujian dan performa operasional.
- Scope:
  - indikator violation rate per exam/course/device
  - trend harian/mingguan
  - anomaly indicators sederhana
- Kompleksitas: Medium
- Dependensi: data quality + event taxonomy stabil.

### H. Device Binding
- Tujuan: 1 akun/session terikat ke device tertentu selama periode ujian.
- Scope:
  - device fingerprint policy
  - binding issuance + revoke flow
  - mismatch handling & exception process
- Kompleksitas: High
- Dependensi: identitas device yang stabil di berbagai vendor.

### I. Stronger Offline Sync
- Tujuan: sinkronisasi log/offline event lebih andal pada jaringan buruk.
- Scope:
  - durable queue + retry exponential backoff
  - idempotency key untuk dedup server
  - conflict handling + partial sync recovery
- Kompleksitas: Medium-High
- Dependensi: contract API sinkronisasi batch/idempotent.

## 2) Prioritas Pengembangan

## MVP (Sudah Selesai / Stabilization)
1. Secure WebView + whitelist + URL pattern exam detection.
2. Entry/exit code flow + session persistence.
3. Violation logging dasar + admin monitoring dasar.
4. Integrasi Android ke Laravel API + fallback fake mode.

## Phase 2 (Prioritas Tinggi - 1 sampai 2 kuartal)
1. Stronger Offline Sync (Medium-High)
2. Export Violation Report (Medium)
3. Role Petugas Tambahan (Medium)
4. Push Notification Admin (Medium)
5. Exam Analytics v1 (Medium)

Alasan Phase 2:
- dampak langsung ke operasional sekolah,
- risiko implementasi masih terkontrol,
- meningkatkan reliability dan usability admin tanpa ketergantungan device-owner rollout besar.

## Phase 3 (Lanjutan Strategis - 2+ kuartal)
1. Lock Task Mode Support (High)
2. Dedicated Device Mode (High)
3. Realtime Monitoring penuh (High)
4. Device Binding (High)
5. Exam Analytics v2 + anomaly detection (Medium-High)

Alasan Phase 3:
- butuh kesiapan infrastruktur IT sekolah,
- melibatkan perubahan operasional dan kebijakan device,
- berisiko tinggi jika dipaksakan sebelum standardisasi device selesai.

## 3) Prioritized Backlog (Ringkas)

| Priority | Feature | Phase | Kompleksitas | Nilai Bisnis | Risiko Teknis |
|---|---|---|---|---|---|
| P1 | Stronger Offline Sync | Phase 2 | Medium-High | Tinggi | Sedang |
| P2 | Export Violation Report | Phase 2 | Medium | Tinggi | Rendah-Sedang |
| P3 | Role Petugas Tambahan | Phase 2 | Medium | Tinggi | Sedang |
| P4 | Push Notification Admin | Phase 2 | Medium | Sedang-Tinggi | Sedang |
| P5 | Exam Analytics v1 | Phase 2 | Medium | Sedang-Tinggi | Sedang |
| P6 | Lock Task Mode Support | Phase 3 | High | Tinggi | Tinggi |
| P7 | Dedicated Device Mode | Phase 3 | High | Tinggi | Tinggi |
| P8 | Realtime Monitoring | Phase 3 | High | Tinggi | Tinggi |
| P9 | Device Binding | Phase 3 | High | Sedang-Tinggi | Tinggi |
| P10 | Exam Analytics v2 | Phase 3 | Medium-High | Sedang | Sedang-Tinggi |

## 4) Technical Notes - Risiko Android Secure Exam Mode

1. Tidak semua device Android mengizinkan kontrol sistem bars/gesture secara konsisten.
2. `FLAG_SECURE` membantu, tetapi tidak menjamin 100% anti-capture di semua vendor ROM.
3. Lock task mode efektif hanya pada device policy yang tepat (device owner / managed profile).
4. Background detection tidak selalu identik dengan intent curang (false positive harus dikelola).
5. OEM customization dapat memecah perilaku back press, multitasking, split-screen, floating window.
6. WebView behavior bisa berbeda antar versi Android System WebView.
7. Reliabilitas secure mode sangat dipengaruhi standar perangkat; BYOD punya risiko tertinggi.
8. Disarankan strategi deployment bertahap:
   - tahap 1: app-level hardening (sudah)
   - tahap 2: policy-level hardening (lock task, dedicated mode)
   - tahap 3: operational hardening (SOP pengawasan + audit).

## Rekomendasi Eksekusi Berikutnya
1. Mulai Phase 2 dari `Stronger Offline Sync` + `Export Violation Report` (quick win reliability + audit).
2. Parallelkan desain RBAC role petugas agar siap saat modul admin diperluas.
3. Siapkan proof-of-concept lock task di 1-2 model tablet standar sekolah sebelum rollout massal.
