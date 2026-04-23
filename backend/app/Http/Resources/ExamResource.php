<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class ExamResource extends JsonResource
{
    /**
     * Transform the resource into an array.
     *
     * @return array<string, mixed>
     */
    public function toArray(Request $request): array
    {
        return [
            'id' => $this->id,
            'name' => $this->name,
            'moodle_course_id' => $this->moodle_course_id,
            'moodle_quiz_id' => $this->moodle_quiz_id,
            'moodle_exam_url' => $this->moodle_exam_url,
            'allowed_domains' => $this->allowed_domains ?? [],
            'allowed_url_patterns' => $this->allowed_url_patterns ?? [],
            'starts_at' => optional($this->starts_at)?->toIso8601String(),
            'ends_at' => optional($this->ends_at)?->toIso8601String(),
            'is_active' => (bool) $this->is_active,
            'updated_at' => optional($this->updated_at)?->toIso8601String(),
        ];
    }
}
