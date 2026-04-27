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
        Schema::create('exam_codes', function (Blueprint $table) {
            $table->id();
            $table->uuid('uuid')->unique();
            $table->foreignId('exam_id')->unique()->constrained('exams')->cascadeOnDelete();
            $table->string('entry_code_hash');
            $table->string('exit_code_hash');
            $table->foreignId('updated_by')->nullable()->constrained('users')->nullOnDelete();
            $table->timestamp('rotated_at')->nullable();
            $table->timestamps();
            $table->softDeletes();
        });

        if (Schema::hasTable('exams')) {
            $exams = DB::table('exams')->select('id', 'entry_code_hash', 'exit_code_hash', 'updated_by', 'updated_at', 'created_at')->get();

            foreach ($exams as $exam) {
                DB::table('exam_codes')->insert([
                    'uuid' => (string) Str::uuid(),
                    'exam_id' => $exam->id,
                    'entry_code_hash' => $exam->entry_code_hash,
                    'exit_code_hash' => $exam->exit_code_hash,
                    'updated_by' => $exam->updated_by,
                    'rotated_at' => $exam->updated_at ?? now(),
                    'created_at' => $exam->created_at ?? now(),
                    'updated_at' => $exam->updated_at ?? now(),
                    'deleted_at' => null,
                ]);
            }
        }
    }

    public function down(): void
    {
        Schema::dropIfExists('exam_codes');
    }
};
