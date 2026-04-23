<?php

namespace Database\Seeders;

use App\Models\AppConfig;
use App\Models\Exam;
use App\Models\User;
use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\Hash;

class ExamBrowserSeeder extends Seeder
{
    public function run(): void
    {
        $admin = User::query()->updateOrCreate(
            ['email' => 'superadmin@sph.local'],
            [
                'name' => 'Super Admin SPH',
                'student_identifier' => null,
                'role' => User::ROLE_ADMIN,
                'password' => Hash::make('admin123'),
                'email_verified_at' => now(),
            ],
        );

        User::query()->updateOrCreate(
            ['email' => 'student.a@sph.local'],
            [
                'name' => 'Student A',
                'student_identifier' => 'SPH-A-001',
                'role' => User::ROLE_STUDENT,
                'password' => Hash::make('1234'),
                'email_verified_at' => now(),
            ],
        );

        Exam::query()->updateOrCreate(
            ['moodle_quiz_id' => 'QUIZ-ALG-001'],
            [
                'name' => 'Algebra Mid Exam',
                'moodle_course_id' => 'COURSE-MATH-7A',
                'moodle_exam_url' => 'https://moodle.sph.ac.id/mod/quiz/view.php?id=101',
                'entry_code_hash' => Hash::make('aaa'),
                'exit_code_hash' => Hash::make('bbb'),
                'allowed_domains' => ['moodle.sph.ac.id'],
                'allowed_url_patterns' => ['/mod/quiz/', '/mod/quiz/attempt.php'],
                'starts_at' => now()->subHour(),
                'ends_at' => now()->addHours(3),
                'is_active' => true,
                'updated_by' => $admin->id,
            ],
        );

        AppConfig::query()->updateOrCreate(
            ['key' => 'default_allowed_domains'],
            ['value' => ['moodle.sph.ac.id']],
        );

        AppConfig::query()->updateOrCreate(
            ['key' => 'default_allowed_url_patterns'],
            ['value' => ['/mod/quiz/', '/course/view.php']],
        );

        AppConfig::query()->updateOrCreate(
            ['key' => 'moodle_base_url'],
            ['value' => ['url' => 'https://moodle.sph.ac.id']],
        );
    }
}

