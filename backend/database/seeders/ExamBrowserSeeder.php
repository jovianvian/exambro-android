<?php

namespace Database\Seeders;

use App\Models\AppSetting;
use App\Models\AppConfig;
use App\Models\Course;
use App\Models\Exam;
use App\Models\ExamCode;
use App\Models\ExamSession;
use App\Models\Student;
use App\Models\User;
use App\Models\ViolationLog;
use App\Models\WhitelistDomain;
use App\Models\UrlPatternConfig;
use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Str;

class ExamBrowserSeeder extends Seeder
{
    public function run(): void
    {
        $admin = User::query()->updateOrCreate(
            ['email' => 'superadmin@sph.local'],
            [
                'uuid' => (string) Str::uuid(),
                'name' => 'Super Admin SPH',
                'student_identifier' => null,
                'role' => User::ROLE_ADMIN,
                'password' => Hash::make('admin123'),
                'email_verified_at' => now(),
            ],
        );

        $studentUser = User::query()->updateOrCreate(
            ['email' => 'student.a@sph.local'],
            [
                'uuid' => (string) Str::uuid(),
                'name' => 'Nadya Putri Arunika',
                'student_identifier' => 'SPH-A-001',
                'role' => User::ROLE_STUDENT,
                'password' => Hash::make('1234'),
                'email_verified_at' => now(),
            ],
        );

        $studentUserB = User::query()->updateOrCreate(
            ['email' => 'student.b@sph.local'],
            [
                'uuid' => (string) Str::uuid(),
                'name' => 'Farel Mahesa',
                'student_identifier' => 'SPH-A-002',
                'role' => User::ROLE_STUDENT,
                'password' => Hash::make('1234'),
                'email_verified_at' => now(),
            ],
        );

        Student::query()->updateOrCreate(
            ['user_id' => $studentUser->id],
            [
                'uuid' => (string) Str::uuid(),
                'student_number' => 'SPH-11-0001',
                'grade_level' => 'Grade 11',
                'classroom' => 'XI IPA 2',
                'moodle_username' => 'nadya.arunika',
                'is_active' => true,
            ],
        );

        Student::query()->updateOrCreate(
            ['user_id' => $studentUserB->id],
            [
                'uuid' => (string) Str::uuid(),
                'student_number' => 'SPH-11-0002',
                'grade_level' => 'Grade 11',
                'classroom' => 'XI IPA 2',
                'moodle_username' => 'farel.mahesa',
                'is_active' => true,
            ],
        );

        $course = Course::query()->updateOrCreate(
            ['code' => 'MATH11'],
            [
                'uuid' => (string) Str::uuid(),
                'name' => 'Mathematics Grade 11',
                'moodle_course_id' => 'COURSE-MATH-11',
                'description' => 'Mathematics course for Grade 11.',
                'is_active' => true,
            ],
        );

        $exam = Exam::query()->updateOrCreate(
            ['moodle_quiz_id' => 'QUIZ-ALG-001'],
            [
                'uuid' => (string) Str::uuid(),
                'name' => 'Algebra Mid Exam',
                'course_id' => $course->id,
                'moodle_course_id' => 'COURSE-MATH-11',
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

        ExamCode::query()->updateOrCreate(
            ['exam_id' => $exam->id],
            [
                'uuid' => (string) Str::uuid(),
                'entry_code_hash' => Hash::make('aaa'),
                'exit_code_hash' => Hash::make('bbb'),
                'updated_by' => $admin->id,
                'rotated_at' => now(),
            ],
        );

        $session = ExamSession::query()->updateOrCreate(
            [
                'exam_id' => $exam->id,
                'student_id' => $studentUser->id,
                'status' => 'active',
            ],
            [
                'session_uuid' => (string) Str::uuid(),
                'course_id' => $course->id,
                'device_id' => 'TAB-SPH-001',
                'device_model' => 'Samsung Galaxy Tab A9',
                'app_version' => '1.0.0',
                'started_at' => now()->subMinutes(10),
                'last_activity_at' => now(),
            ],
        );

        ViolationLog::query()->updateOrCreate(
            [
                'exam_session_id' => $session->id,
                'event_type' => 'FORBIDDEN_URL_ATTEMPT',
                'occurred_at' => now()->startOfDay()->addHours(8)->addMinutes(15),
            ],
            [
                'exam_id' => $exam->id,
                'course_id' => $course->id,
                'student_id' => $studentUser->id,
                'message' => 'Attempted to open forbidden URL from exam page.',
                'current_url' => 'https://google.com',
                'severity' => 'high',
                'metadata' => ['source' => 'android-webview'],
                'synced_at' => null,
            ],
        );

        WhitelistDomain::query()->updateOrCreate(
            ['domain' => 'moodle.sph.ac.id'],
            [
                'uuid' => (string) Str::uuid(),
                'is_active' => true,
                'notes' => 'Primary Moodle domain',
                'created_by' => $admin->id,
            ],
        );

        WhitelistDomain::query()->updateOrCreate(
            ['domain' => 'cdn.moodle.sph.ac.id'],
            [
                'uuid' => (string) Str::uuid(),
                'is_active' => true,
                'notes' => 'Moodle static content domain',
                'created_by' => $admin->id,
            ],
        );

        UrlPatternConfig::query()->updateOrCreate(
            ['name' => 'Quiz Entry'],
            [
                'uuid' => (string) Str::uuid(),
                'pattern' => '/mod/quiz/view.php*',
                'is_regex' => false,
                'is_exam_entry_point' => true,
                'is_active' => true,
                'description' => 'Moodle quiz entry page',
                'created_by' => $admin->id,
            ],
        );

        UrlPatternConfig::query()->updateOrCreate(
            ['name' => 'Quiz Attempt'],
            [
                'uuid' => (string) Str::uuid(),
                'pattern' => '.*/mod/quiz/attempt.php.*',
                'is_regex' => true,
                'is_exam_entry_point' => true,
                'is_active' => true,
                'description' => 'Moodle quiz attempt page',
                'created_by' => $admin->id,
            ],
        );

        AppSetting::query()->updateOrCreate(
            ['key' => 'moodle_base_url'],
            [
                'group' => 'general',
                'value' => ['url' => 'https://moodle.sph.ac.id'],
                'autoload' => true,
            ],
        );

        AppSetting::query()->updateOrCreate(
            ['key' => 'strict_exam_mode'],
            [
                'group' => 'security',
                'value' => ['enabled' => true],
                'autoload' => true,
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
