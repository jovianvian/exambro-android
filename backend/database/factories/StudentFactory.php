<?php

namespace Database\Factories;

use App\Models\Student;
use App\Models\User;
use Illuminate\Database\Eloquent\Factories\Factory;
use Illuminate\Support\Str;

/**
 * @extends Factory<Student>
 */
class StudentFactory extends Factory
{
    protected $model = Student::class;

    public function definition(): array
    {
        return [
            'uuid' => (string) Str::uuid(),
            'user_id' => User::factory()->state(['role' => User::ROLE_STUDENT]),
            'student_number' => strtoupper(fake()->bothify('SPH-##-####')),
            'grade_level' => 'Grade '.fake()->numberBetween(7, 12),
            'classroom' => fake()->randomElement(['A', 'B', 'C']),
            'moodle_username' => fake()->userName(),
            'is_active' => true,
        ];
    }
}
