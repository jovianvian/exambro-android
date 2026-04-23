<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class ViolationLogResource extends JsonResource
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
            'exam_session_id' => $this->exam_session_id,
            'exam_id' => $this->exam_id,
            'student_id' => $this->student_id,
            'event_type' => $this->event_type,
            'severity' => $this->severity,
            'metadata' => $this->metadata ?? [],
            'occurred_at' => optional($this->occurred_at)?->toIso8601String(),
            'exam' => $this->whenLoaded('exam'),
            'student' => $this->whenLoaded('student'),
            'exam_session' => $this->whenLoaded('examSession'),
        ];
    }
}
