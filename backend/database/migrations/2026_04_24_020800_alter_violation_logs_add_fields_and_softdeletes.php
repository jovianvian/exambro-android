<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::table('violation_logs', function (Blueprint $table) {
            $table->foreignId('course_id')->nullable()->after('exam_id')->constrained('courses')->nullOnDelete();
            $table->text('message')->nullable()->after('event_type');
            $table->text('current_url')->nullable()->after('message');
            $table->timestamp('synced_at')->nullable()->after('occurred_at');
            $table->softDeletes();
        });
    }

    public function down(): void
    {
        Schema::table('violation_logs', function (Blueprint $table) {
            $table->dropConstrainedForeignId('course_id');
            $table->dropColumn(['message', 'current_url', 'synced_at', 'deleted_at']);
        });
    }
};
