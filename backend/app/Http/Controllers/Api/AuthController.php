<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\AdminLoginRequest;
use App\Http\Requests\StudentLoginRequest;
use App\Models\User;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Hash;
use Illuminate\Validation\ValidationException;

class AuthController extends Controller
{
    public function adminLogin(AdminLoginRequest $request)
    {
        $user = User::query()
            ->where('email', $request->string('email'))
            ->where('role', User::ROLE_ADMIN)
            ->first();

        if (!$user || !Hash::check($request->string('password'), $user->password)) {
            throw ValidationException::withMessages([
                'email' => ['Kredensial admin tidak valid.'],
            ]);
        }

        $token = $user->createToken($request->string('device_name', 'admin-device'))->plainTextToken;

        return response()->json([
            'token' => $token,
            'user' => $user,
        ]);
    }

    public function studentLogin(StudentLoginRequest $request)
    {
        $user = User::query()
            ->where('student_identifier', $request->string('student_identifier'))
            ->where('role', User::ROLE_STUDENT)
            ->first();

        if (!$user || !Hash::check($request->string('password'), $user->password)) {
            throw ValidationException::withMessages([
                'student_identifier' => ['Kredensial siswa tidak valid.'],
            ]);
        }

        $token = $user->createToken($request->string('device_id', 'student-device'))->plainTextToken;

        return response()->json([
            'token' => $token,
            'user' => $user,
            'device_context' => [
                'device_id' => $request->string('device_id'),
                'device_model' => $request->string('device_model'),
                'app_version' => $request->string('app_version'),
            ],
        ]);
    }

    public function me(Request $request)
    {
        return response()->json([
            'user' => $request->user(),
        ]);
    }

    public function logout(Request $request)
    {
        $request->user()?->currentAccessToken()?->delete();

        return response()->json([
            'message' => 'Logout berhasil.',
        ]);
    }
}
