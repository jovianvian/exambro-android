<?php

namespace App\Services;

use App\Models\AccessCodeHistory;
use App\Models\Exam;
use App\Models\User;
use Illuminate\Support\Facades\Hash;

class ExamCodeService
{
    public function verifyEntryCode(Exam $exam, string $code): bool
    {
        return Hash::check($code, $exam->entry_code_hash);
    }

    public function verifyExitCode(Exam $exam, string $code): bool
    {
        return Hash::check($code, $exam->exit_code_hash);
    }

    public function updateCodes(Exam $exam, string $entryCode, string $exitCode, User $actor): Exam
    {
        $exam->entry_code_hash = Hash::make($entryCode);
        $exam->exit_code_hash = Hash::make($exitCode);
        $exam->updated_by = $actor->id;
        $exam->save();

        AccessCodeHistory::create([
            'exam_id' => $exam->id,
            'updated_by' => $actor->id,
            'code_type' => 'entry',
            'code_hash' => $exam->entry_code_hash,
        ]);

        AccessCodeHistory::create([
            'exam_id' => $exam->id,
            'updated_by' => $actor->id,
            'code_type' => 'exit',
            'code_hash' => $exam->exit_code_hash,
        ]);

        return $exam->refresh();
    }
}

