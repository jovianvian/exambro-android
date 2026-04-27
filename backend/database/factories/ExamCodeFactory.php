<?php

namespace Database\Factories;

use App\Models\Exam;
use App\Models\ExamCode;
use App\Models\User;
use Illuminate\Database\Eloquent\Factories\Factory;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Str;

/**
 * @extends Factory<ExamCode>
 */
class ExamCodeFactory extends Factory
{
    protected $model = ExamCode::class;

    public function definition(): array
    {
        return [
            'uuid' => (string) Str::uuid(),
            'exam_id' => Exam::factory(),
            'entry_code_hash' => Hash::make('entry123'),
            'exit_code_hash' => Hash::make('exit123'),
            'updated_by' => User::factory()->state(['role' => User::ROLE_ADMIN]),
            'rotated_at' => now(),
        ];
    }
}
