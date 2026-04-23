<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

class LogViolationRequest extends FormRequest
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
            'event_type' => ['required', 'string', 'max:120'],
            'severity' => ['required', 'in:low,medium,high'],
            'metadata' => ['nullable', 'array'],
            'occurred_at' => ['nullable', 'date'],
        ];
    }
}
