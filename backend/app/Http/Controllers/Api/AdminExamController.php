<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\UpdateExamCodesRequest;
use App\Http\Requests\UpsertExamRequest;
use App\Http\Resources\ExamResource;
use App\Models\Exam;
use App\Services\ExamCodeService;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Hash;

class AdminExamController extends Controller
{
    public function __construct(private readonly ExamCodeService $examCodeService)
    {
    }

    public function index(Request $request)
    {
        $exams = Exam::query()
            ->when($request->filled('is_active'), function ($query) use ($request) {
                $query->where('is_active', filter_var($request->input('is_active'), FILTER_VALIDATE_BOOLEAN));
            })
            ->orderByDesc('created_at')
            ->paginate(15);

        return ExamResource::collection($exams);
    }

    public function store(UpsertExamRequest $request)
    {
        $exam = Exam::query()->create([
            'name' => $request->string('name'),
            'moodle_course_id' => $request->string('moodle_course_id'),
            'moodle_quiz_id' => $request->string('moodle_quiz_id'),
            'moodle_exam_url' => $request->string('moodle_exam_url'),
            'entry_code_hash' => Hash::make($request->string('entry_code')),
            'exit_code_hash' => Hash::make($request->string('exit_code')),
            'allowed_domains' => $request->input('allowed_domains'),
            'allowed_url_patterns' => $request->input('allowed_url_patterns'),
            'starts_at' => $request->date('starts_at'),
            'ends_at' => $request->date('ends_at'),
            'is_active' => $request->boolean('is_active', true),
            'updated_by' => $request->user()->id,
        ]);

        return response()->json([
            'message' => 'Ujian berhasil dibuat.',
            'data' => new ExamResource($exam),
        ], 201);
    }

    public function update(UpsertExamRequest $request, Exam $exam)
    {
        $exam->fill([
            'name' => $request->string('name'),
            'moodle_course_id' => $request->string('moodle_course_id'),
            'moodle_quiz_id' => $request->string('moodle_quiz_id'),
            'moodle_exam_url' => $request->string('moodle_exam_url'),
            'allowed_domains' => $request->input('allowed_domains'),
            'allowed_url_patterns' => $request->input('allowed_url_patterns'),
            'starts_at' => $request->date('starts_at'),
            'ends_at' => $request->date('ends_at'),
            'is_active' => $request->boolean('is_active', true),
            'updated_by' => $request->user()->id,
        ])->save();

        $this->examCodeService->updateCodes(
            $exam,
            $request->string('entry_code'),
            $request->string('exit_code'),
            $request->user(),
        );

        return response()->json([
            'message' => 'Ujian berhasil diperbarui.',
            'data' => new ExamResource($exam->fresh()),
        ]);
    }

    public function updateCodes(UpdateExamCodesRequest $request, Exam $exam)
    {
        $updatedExam = $this->examCodeService->updateCodes(
            $exam,
            $request->string('entry_code'),
            $request->string('exit_code'),
            $request->user(),
        );

        return response()->json([
            'message' => 'Kode ujian berhasil diperbarui.',
            'data' => new ExamResource($updatedExam),
        ]);
    }
}
