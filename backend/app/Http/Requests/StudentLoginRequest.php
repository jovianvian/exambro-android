<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

class StudentLoginRequest extends FormRequest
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
            'student_identifier' => ['required', 'string', 'max:100'],
            'password' => ['required', 'string', 'min:4'],
            'device_id' => ['nullable', 'string', 'max:120'],
            'device_model' => ['nullable', 'string', 'max:200'],
            'app_version' => ['nullable', 'string', 'max:50'],
        ];
    }
}
