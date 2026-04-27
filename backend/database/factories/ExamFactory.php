<?php

namespace Database\Factories;

use App\Models\Course;
use App\Models\Exam;
use App\Models\User;
use Illuminate\Database\Eloquent\Factories\Factory;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Str;

/**
 * @extends Factory<Exam>
 */
class ExamFactory extends Factory
{
    protected $model = Exam::class;

    public function definition(): array
    {
        return [
            'uuid' => (string) Str::uuid(),
            'name' => fake()->sentence(4),
            'course_id' => Course::factory(),
            'moodle_course_id' => strtoupper(fake()->bothify('MDL-COURSE-###')),
            'moodle_quiz_id' => strtoupper(fake()->bothify('MDL-QUIZ-###')),
            'moodle_exam_url' => 'https://moodle.sph.ac.id/mod/quiz/view.php?id='.fake()->numberBetween(100, 999),
            'entry_code_hash' => Hash::make('abc123'),
            'exit_code_hash' => Hash::make('xyz123'),
            'allowed_domains' => ['moodle.sph.ac.id'],
            'allowed_url_patterns' => ['/mod/quiz/', '/mod/quiz/attempt.php'],
            'starts_at' => now()->subHour(),
            'ends_at' => now()->addHours(2),
            'is_active' => true,
            'updated_by' => User::factory()->state(['role' => User::ROLE_ADMIN]),
        ];
    }
}
