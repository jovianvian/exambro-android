<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Resources\ExamSessionResource;
use App\Http\Resources\ViolationLogResource;
use App\Models\ExamSession;
use App\Models\ViolationLog;
use Illuminate\Http\Request;

class AdminMonitoringController extends Controller
{
    public function dashboardSummary()
    {
        $activeSessions = ExamSession::query()->where('status', 'active')->count();
        $todayViolations = ViolationLog::query()->whereDate('occurred_at', now()->toDateString())->count();
        $highSeverityViolations = ViolationLog::query()->where('severity', 'high')->count();

        return response()->json([
            'data' => [
                'active_sessions' => $activeSessions,
                'today_violations' => $todayViolations,
                'high_severity_violations' => $highSeverityViolations,
            ],
        ]);
    }

    public function activeSessions()
    {
        $sessions = ExamSession::query()
            ->with(['exam:id,name,moodle_course_id,moodle_quiz_id', 'student:id,name,student_identifier,email'])
            ->where('status', 'active')
            ->orderByDesc('started_at')
            ->paginate(20);

        return ExamSessionResource::collection($sessions);
    }

    public function violations(Request $request)
    {
        $logs = ViolationLog::query()
            ->with(['exam:id,name', 'student:id,name,student_identifier', 'examSession:id,session_uuid,status'])
            ->when($request->filled('severity'), fn ($q) => $q->where('severity', $request->input('severity')))
            ->when($request->filled('event_type'), fn ($q) => $q->where('event_type', $request->input('event_type')))
            ->when($request->filled('exam_id'), fn ($q) => $q->where('exam_id', $request->integer('exam_id')))
            ->orderByDesc('occurred_at')
            ->paginate(30);

        return ViolationLogResource::collection($logs);
    }
}
