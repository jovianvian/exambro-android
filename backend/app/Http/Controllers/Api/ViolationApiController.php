<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\Api\AdminViolationIndexApiRequest;
use App\Http\Requests\Api\LogViolationApiRequest;
use App\Models\Exam;
use App\Models\ViolationLog;
use App\Support\ApiResponse;
use Illuminate\Support\Facades\Log;

class ViolationApiController extends Controller
{
    public function log(LogViolationApiRequest $request)
    {
        $exam = Exam::query()->findOrFail($request->integer('exam_id'));

        $violation = ViolationLog::query()->create([
            'exam_session_id' => $request->integer('exam_session_id'),
            'exam_id' => $request->integer('exam_id'),
            'course_id' => $exam->course_id,
            'student_id' => $request->integer('student_id'),
            'event_type' => $request->string('event_type'),
            'severity' => $request->string('severity'),
            'metadata' => $request->input('metadata', []),
            'occurred_at' => $request->date('occurred_at') ?? now(),
        ]);
        Log::info('Violation log stored', [
            'violation_id' => $violation->id,
            'exam_id' => $violation->exam_id,
            'student_id' => $violation->student_id,
            'event_type' => $violation->event_type,
            'severity' => $violation->severity,
        ]);

        return ApiResponse::success($violation, 'Violation log stored.', 201);
    }

    public function adminIndex(AdminViolationIndexApiRequest $request)
    {
        $logs = ViolationLog::query()
            ->with(['exam:id,name', 'student:id,name,email,student_identifier', 'examSession:id,session_uuid,status'])
            ->when($request->filled('event_type'), fn ($q) => $q->where('event_type', $request->string('event_type')))
            ->when($request->filled('severity'), fn ($q) => $q->where('severity', $request->string('severity')))
            ->when($request->filled('exam_id'), fn ($q) => $q->where('exam_id', $request->integer('exam_id')))
            ->when($request->filled('student_id'), fn ($q) => $q->where('student_id', $request->integer('student_id')))
            ->when($request->filled('date_from'), fn ($q) => $q->whereDate('occurred_at', '>=', $request->date('date_from')))
            ->when($request->filled('date_to'), fn ($q) => $q->whereDate('occurred_at', '<=', $request->date('date_to')))
            ->orderByDesc('occurred_at')
            ->paginate($request->integer('per_page', 30));
        Log::info('Admin violation list fetched', [
            'total' => $logs->total(),
            'page' => $logs->currentPage(),
        ]);

        return ApiResponse::success($logs->items(), 'Admin violation list fetched.', 200, [
            'current_page' => $logs->currentPage(),
            'last_page' => $logs->lastPage(),
            'per_page' => $logs->perPage(),
            'total' => $logs->total(),
        ]);
    }
}
