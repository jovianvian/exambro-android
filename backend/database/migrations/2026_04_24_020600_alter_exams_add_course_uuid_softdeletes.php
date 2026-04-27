<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Schema;
use Illuminate\Support\Str;

return new class extends Migration
{
    public function up(): void
    {
        Schema::table('exams', function (Blueprint $table) {
            $table->uuid('uuid')->nullable()->unique()->after('id');
            $table->foreignId('course_id')->nullable()->after('name')->constrained('courses')->nullOnDelete();
            $table->softDeletes();
        });

        DB::table('exams')->orderBy('id')->get(['id', 'moodle_course_id'])->each(function ($exam) {
            $courseId = null;

            if (!empty($exam->moodle_course_id)) {
                $course = DB::table('courses')->where('moodle_course_id', $exam->moodle_course_id)->first();
                $courseId = $course?->id;
            }

            DB::table('exams')->where('id', $exam->id)->update([
                'uuid' => (string) Str::uuid(),
                'course_id' => $courseId,
            ]);
        });
    }

    public function down(): void
    {
        Schema::table('exams', function (Blueprint $table) {
            $table->dropConstrainedForeignId('course_id');
            $table->dropColumn(['uuid', 'deleted_at']);
        });
    }
};
