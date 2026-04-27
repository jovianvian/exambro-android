<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::table('exam_sessions', function (Blueprint $table) {
            $table->foreignId('course_id')->nullable()->after('exam_id')->constrained('courses')->nullOnDelete();
            $table->softDeletes();
        });

        DB::table('exam_sessions')
            ->join('exams', 'exams.id', '=', 'exam_sessions.exam_id')
            ->whereNotNull('exams.course_id')
            ->update([
                'exam_sessions.course_id' => DB::raw('exams.course_id'),
            ]);
    }

    public function down(): void
    {
        Schema::table('exam_sessions', function (Blueprint $table) {
            $table->dropConstrainedForeignId('course_id');
            $table->dropColumn('deleted_at');
        });
    }
};
