<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\Api\PatchExamEntryCodeApiRequest;
use App\Http\Requests\Api\PatchExamExitCodeApiRequest;
use App\Models\Exam;
use App\Models\User;
use App\Services\ExamCodeService;
use App\Support\ApiResponse;
use Illuminate\Support\Facades\Log;

class AdminExamCodeApiController extends Controller
{
    public function __construct(private readonly ExamCodeService $examCodeService)
    {
    }

    public function patchEntryCode(PatchExamEntryCodeApiRequest $request, int $id)
    {
        $exam = Exam::query()->findOrFail($id);
        $actor = $request->user() instanceof User ? $request->user() : User::query()->where('role', User::ROLE_ADMIN)->firstOrFail();
        $updated = $this->examCodeService->updateEntryCode($exam, $request->string('entry_code'), $actor);
        Log::info('Exam entry code updated', [
            'exam_id' => $exam->id,
            'updated_by' => $actor->id,
        ]);

        return ApiResponse::success($updated, 'Exam entry code updated.');
    }

    public function patchExitCode(PatchExamExitCodeApiRequest $request, int $id)
    {
        $exam = Exam::query()->findOrFail($id);
        $actor = $request->user() instanceof User ? $request->user() : User::query()->where('role', User::ROLE_ADMIN)->firstOrFail();
        $updated = $this->examCodeService->updateExitCode($exam, $request->string('exit_code'), $actor);
        Log::info('Exam exit code updated', [
            'exam_id' => $exam->id,
            'updated_by' => $actor->id,
        ]);

        return ApiResponse::success($updated, 'Exam exit code updated.');
    }
}
