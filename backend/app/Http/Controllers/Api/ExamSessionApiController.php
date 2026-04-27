<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\Api\EndExamSessionApiRequest;
use App\Http\Requests\Api\StartExamSessionApiRequest;
use App\Http\Requests\Api\VerifyEntryCodeApiRequest;
use App\Http\Requests\Api\VerifyExitCodeApiRequest;
use App\Models\Exam;
use App\Models\ExamSession;
use App\Services\ExamCodeService;
use App\Services\ExamSessionService;
use App\Support\ApiResponse;
use Illuminate\Support\Facades\Log;

class ExamSessionApiController extends Controller
{
    public function __construct(
        private readonly ExamCodeService $examCodeService,
        private readonly ExamSessionService $examSessionService,
    ) {
    }

    public function verifyEntryCode(VerifyEntryCodeApiRequest $request)
    {
        $exam = Exam::query()->findOrFail($request->integer('exam_id'));
        $valid = $this->examSessionService->verifyEntryCode($exam, $request->string('code'), $this->examCodeService);
        Log::info('Exam entry code verification', [
            'exam_id' => $exam->id,
            'is_valid' => $valid,
        ]);

        return ApiResponse::success([
            'exam_id' => $exam->id,
            'is_valid' => $valid,
        ], $valid ? 'Entry code is valid.' : 'Entry code is invalid.');
    }

    public function verifyExitCode(VerifyExitCodeApiRequest $request)
    {
        $session = ExamSession::query()->with('exam')->findOrFail($request->integer('exam_session_id'));
        $valid = $this->examSessionService->verifyExitCode($session, $request->string('code'), $this->examCodeService);
        Log::info('Exam exit code verification', [
            'exam_session_id' => $session->id,
            'is_valid' => $valid,
        ]);

        return ApiResponse::success([
            'exam_session_id' => $session->id,
            'is_valid' => $valid,
        ], $valid ? 'Exit code is valid.' : 'Exit code is invalid.');
    }

    public function startSession(StartExamSessionApiRequest $request)
    {
        $session = $this->examSessionService->startSession($request->validated());
        Log::info('Exam session started', [
            'exam_session_id' => $session->id,
            'exam_id' => $session->exam_id,
            'student_id' => $session->student_id,
        ]);

        return ApiResponse::success($session, 'Exam session started.', 201);
    }

    public function endSession(EndExamSessionApiRequest $request)
    {
        $session = ExamSession::query()->findOrFail($request->integer('exam_session_id'));
        $session = $this->examSessionService->endSession($session);
        Log::info('Exam session ended', [
            'exam_session_id' => $session->id,
            'exam_id' => $session->exam_id,
            'student_id' => $session->student_id,
        ]);

        return ApiResponse::success($session, 'Exam session ended.');
    }
}
