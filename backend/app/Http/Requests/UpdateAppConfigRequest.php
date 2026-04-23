<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

class UpdateAppConfigRequest extends FormRequest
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
            'default_allowed_domains' => ['nullable', 'array'],
            'default_allowed_domains.*' => ['string', 'max:255'],
            'default_allowed_url_patterns' => ['nullable', 'array'],
            'default_allowed_url_patterns.*' => ['string', 'max:255'],
            'moodle_base_url' => ['nullable', 'url'],
            'suspicious_event_threshold' => ['nullable', 'integer', 'min:1', 'max:1000'],
        ];
    }
}
