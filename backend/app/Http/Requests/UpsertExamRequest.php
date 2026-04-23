<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

class UpsertExamRequest extends FormRequest
{
    /**
     * Determine if the user is authorized to make this request.
     */
    public function authorize(): bool
    {
        return true;
    }

    /**
     * Get the validation rules that apply to the request.
     *
     */
    public function rules(): array
    {
        return [
            'name' => ['required', 'string', 'max:150'],
            'moodle_course_id' => ['required', 'string', 'max:80'],
            'moodle_quiz_id' => ['required', 'string', 'max:80'],
            'moodle_exam_url' => ['required', 'url'],
            'entry_code' => ['required', 'string', 'size:3'],
            'exit_code' => ['required', 'string', 'size:3'],
            'allowed_domains' => ['nullable', 'array'],
            'allowed_domains.*' => ['string', 'max:255'],
            'allowed_url_patterns' => ['nullable', 'array'],
            'allowed_url_patterns.*' => ['string', 'max:255'],
            'starts_at' => ['nullable', 'date'],
            'ends_at' => ['nullable', 'date', 'after_or_equal:starts_at'],
            'is_active' => ['sometimes', 'boolean'],
        ];
    }
}
