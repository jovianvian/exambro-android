<?php

namespace Database\Factories;

use App\Models\Course;
use Illuminate\Database\Eloquent\Factories\Factory;
use Illuminate\Support\Str;

/**
 * @extends Factory<Course>
 */
class CourseFactory extends Factory
{
    protected $model = Course::class;

    public function definition(): array
    {
        return [
            'uuid' => (string) Str::uuid(),
            'code' => strtoupper(fake()->bothify('CRS-###')),
            'name' => fake()->sentence(3),
            'moodle_course_id' => strtoupper(fake()->bothify('MDL-COURSE-###')),
            'description' => fake()->sentence(),
            'is_active' => true,
        ];
    }
}
