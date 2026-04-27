<?php

namespace App\Services;

use App\Models\AccessCodeHistory;
use App\Models\Exam;
use App\Models\ExamCode;
use App\Models\User;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Str;

class ExamCodeService
{
    public function verifyEntryCode(Exam $exam, string $code): bool
    {
        $hash = $exam->examCode?->entry_code_hash ?? $exam->entry_code_hash;

        return !empty($hash) && Hash::check($code, $hash);
    }

    public function verifyExitCode(Exam $exam, string $code): bool
    {
        $hash = $exam->examCode?->exit_code_hash ?? $exam->exit_code_hash;

        return !empty($hash) && Hash::check($code, $hash);
    }

    public function updateCodes(Exam $exam, string $entryCode, string $exitCode, User $actor): Exam
    {
        $this->updateEntryCode($exam, $entryCode, $actor);
        $this->updateExitCode($exam, $exitCode, $actor);

        return $exam->refresh();
    }

    public function updateEntryCode(Exam $exam, string $entryCode, User $actor): Exam
    {
        $entryCodeHash = Hash::make($entryCode);
        $examCode = ExamCode::query()->firstOrNew(['exam_id' => $exam->id]);
        $examCode->uuid = $examCode->uuid ?: (string) Str::uuid();
        $examCode->entry_code_hash = $entryCodeHash;
        $examCode->exit_code_hash = $examCode->exit_code_hash ?: ($exam->examCode?->exit_code_hash ?? $exam->exit_code_hash);
        $examCode->updated_by = $actor->id;
        $examCode->rotated_at = now();
        $examCode->save();

        $exam->entry_code_hash = $entryCodeHash;
        $exam->updated_by = $actor->id;
        $exam->save();

        AccessCodeHistory::create([
            'exam_id' => $exam->id,
            'updated_by' => $actor->id,
            'code_type' => 'entry',
            'code_hash' => $examCode->entry_code_hash,
        ]);

        return $exam->refresh();
    }

    public function updateExitCode(Exam $exam, string $exitCode, User $actor): Exam
    {
        $exitCodeHash = Hash::make($exitCode);
        $examCode = ExamCode::query()->firstOrNew(['exam_id' => $exam->id]);
        $examCode->uuid = $examCode->uuid ?: (string) Str::uuid();
        $examCode->entry_code_hash = $examCode->entry_code_hash ?: ($exam->examCode?->entry_code_hash ?? $exam->entry_code_hash);
        $examCode->exit_code_hash = $exitCodeHash;
        $examCode->updated_by = $actor->id;
        $examCode->rotated_at = now();
        $examCode->save();

        $exam->exit_code_hash = $exitCodeHash;
        $exam->updated_by = $actor->id;
        $exam->save();

        AccessCodeHistory::create([
            'exam_id' => $exam->id,
            'updated_by' => $actor->id,
            'code_type' => 'exit',
            'code_hash' => $examCode->exit_code_hash,
        ]);

        return $exam->refresh();
    }
}
