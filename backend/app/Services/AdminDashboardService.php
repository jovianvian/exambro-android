<?php

namespace App\Services;

use App\Models\Exam;
use App\Models\ExamSession;
use App\Models\ViolationLog;

class AdminDashboardService
{
    public function summary(): array
    {
        return [
            'active_exams' => Exam::query()->where('is_active', true)->count(),
            'active_students' => ExamSession::query()->where('status', 'active')->distinct('student_id')->count('student_id'),
            'active_sessions' => ExamSession::query()->where('status', 'active')->count(),
            'violations_today' => ViolationLog::query()->whereDate('occurred_at', now()->toDateString())->count(),
        ];
    }
}
