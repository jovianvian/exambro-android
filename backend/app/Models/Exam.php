<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;
use Illuminate\Database\Eloquent\Model;

class Exam extends Model
{
    use HasFactory;

    protected $fillable = [
        'name',
        'moodle_course_id',
        'moodle_quiz_id',
        'moodle_exam_url',
        'entry_code_hash',
        'exit_code_hash',
        'allowed_domains',
        'allowed_url_patterns',
        'starts_at',
        'ends_at',
        'is_active',
        'updated_by',
    ];

    protected function casts(): array
    {
        return [
            'allowed_domains' => 'array',
            'allowed_url_patterns' => 'array',
            'starts_at' => 'datetime',
            'ends_at' => 'datetime',
            'is_active' => 'boolean',
        ];
    }

    public function sessions(): HasMany
    {
        return $this->hasMany(ExamSession::class);
    }

    public function accessCodeHistories(): HasMany
    {
        return $this->hasMany(AccessCodeHistory::class);
    }

    public function updater(): BelongsTo
    {
        return $this->belongsTo(User::class, 'updated_by');
    }
}
