<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\LogViolationRequest;
use App\Http\Requests\VerifyAccessCodeRequest;
use App\Http\Resources\ExamSessionResource;
use App\Http\Resources\ViolationLogResource;
use App\Models\Exam;
use App\Models\ExamSession;
use App\Models\ViolationLog;
use App\Services\ExamCodeService;
use Illuminate\Http\Request;
use Illuminate\Support\Str;

class StudentExamController extends Controller
{
    public function __construct(private readonly ExamCodeService $examCodeService)
    {
    }

    public function activeExamList(Request $request)
    {
        $exams = Exam::query()
            ->where('is_active', true)
            ->orderByDesc('starts_at')
            ->get();

        return response()->json([
            'data' => $exams,
        ]);
    }

    public function activeSession(Request $request)
    {
        $session = ExamSession::query()
            ->where('student_id', $request->user()->id)
            ->where('status', 'active')
            ->latest('started_at')
            ->first();

        return response()->json([
            'data' => $session ? new ExamSessionResource($session->load('exam')) : null,
        ]);
    }

    public function verifyEntryCode(VerifyAccessCodeRequest $request, Exam $exam)
    {
        if (!$exam->is_active) {
            return response()->json(['message' => 'Ujian tidak aktif.'], 422);
        }

        if (!$this->examCodeService->verifyEntryCode($exam, $request->string('code'))) {
            return response()->json(['message' => 'Kode masuk salah.'], 422);
        }

        $session = ExamSession::query()->updateOrCreate(
            [
                'exam_id' => $exam->id,
                'student_id' => $request->user()->id,
                'status' => 'active',
            ],
            [
                'session_uuid' => (string) Str::uuid(),
                'course_id' => $exam->course_id,
                'device_id' => $request->string('device_id'),
                'device_model' => $request->string('device_model'),
                'app_version' => $request->string('app_version'),
                'started_at' => now(),
                'last_activity_at' => now(),
            ],
        );

        return response()->json([
            'message' => 'Kode masuk valid.',
            'data' => new ExamSessionResource($session->load('exam')),
        ]);
    }

    public function verifyExitCode(VerifyAccessCodeRequest $request, ExamSession $session)
    {
        if ((int) $session->student_id !== (int) $request->user()->id) {
            return response()->json(['message' => 'Sesi ujian tidak ditemukan.'], 404);
        }

        if (!$this->examCodeService->verifyExitCode($session->exam, $request->string('code'))) {
            return response()->json(['message' => 'Kode keluar salah.'], 422);
        }

        $session->status = 'completed';
        $session->ended_at = now();
        $session->last_activity_at = now();
        $session->save();

        return response()->json([
            'message' => 'Sesi ujian ditutup.',
            'data' => new ExamSessionResource($session->fresh()->load('exam')),
        ]);
    }

    public function logViolation(LogViolationRequest $request, ExamSession $session)
    {
        if ((int) $session->student_id !== (int) $request->user()->id) {
            return response()->json(['message' => 'Sesi ujian tidak valid.'], 404);
        }

        $violation = ViolationLog::query()->create([
            'exam_session_id' => $session->id,
            'exam_id' => $session->exam_id,
            'course_id' => $session->course_id,
            'student_id' => $session->student_id,
            'event_type' => $request->string('event_type'),
            'message' => $request->input('metadata.message'),
            'current_url' => $request->input('metadata.current_url'),
            'severity' => $request->string('severity'),
            'metadata' => $request->input('metadata', []),
            'occurred_at' => $request->date('occurred_at') ?? now(),
        ]);

        $session->last_activity_at = now();
        $session->save();

        return response()->json([
            'message' => 'Log pelanggaran tersimpan.',
            'data' => new ViolationLogResource($violation),
        ], 201);
    }
}
