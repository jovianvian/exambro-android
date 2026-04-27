<?php

namespace App\Services;

use App\Models\Exam;
use App\Models\ExamSession;
use Illuminate\Support\Str;

class ExamSessionService
{
    public function verifyEntryCode(Exam $exam, string $code, ExamCodeService $examCodeService): bool
    {
        return $examCodeService->verifyEntryCode($exam, $code);
    }

    public function verifyExitCode(ExamSession $session, string $code, ExamCodeService $examCodeService): bool
    {
        return $examCodeService->verifyExitCode($session->exam, $code);
    }

    public function startSession(array $payload): ExamSession
    {
        $exam = Exam::query()->findOrFail($payload['exam_id']);

        return ExamSession::query()->create([
            'session_uuid' => (string) Str::uuid(),
            'exam_id' => $payload['exam_id'],
            'course_id' => $exam->course_id,
            'student_id' => $payload['student_id'],
            'status' => 'active',
            'device_id' => $payload['device_id'] ?? null,
            'device_model' => $payload['device_model'] ?? null,
            'app_version' => $payload['app_version'] ?? null,
            'started_at' => now(),
            'last_activity_at' => now(),
        ]);
    }

    public function endSession(ExamSession $session): ExamSession
    {
        $session->status = 'completed';
        $session->ended_at = now();
        $session->last_activity_at = now();
        $session->save();

        return $session->fresh();
    }
}
