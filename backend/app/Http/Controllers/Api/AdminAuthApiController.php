<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\Api\AdminLoginApiRequest;
use App\Models\User;
use App\Support\ApiResponse;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Facades\Log;

class AdminAuthApiController extends Controller
{
    public function login(AdminLoginApiRequest $request)
    {
        $user = User::query()
            ->where('email', $request->string('email'))
            ->where('role', User::ROLE_ADMIN)
            ->first();

        if (!$user || !Hash::check($request->string('password'), $user->password)) {
            Log::warning('Admin login failed', [
                'email' => (string) $request->string('email'),
            ]);
            return ApiResponse::error('Invalid admin credentials.', 422, [
                'email' => ['The provided credentials are incorrect.'],
            ]);
        }

        $token = $user->createToken($request->string('device_name', 'admin-api-device'))->plainTextToken;
        Log::info('Admin login successful', [
            'admin_id' => $user->id,
            'email' => $user->email,
        ]);

        return ApiResponse::success([
            'token' => $token,
            'token_type' => 'Bearer',
            'admin' => $user,
        ], 'Admin login successful.');
    }
}
