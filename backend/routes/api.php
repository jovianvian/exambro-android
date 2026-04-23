<?php

use App\Http\Controllers\Api\AdminExamController;
use App\Http\Controllers\Api\AdminMonitoringController;
use App\Http\Controllers\Api\AppConfigController;
use App\Http\Controllers\Api\AuthController;
use App\Http\Controllers\Api\StudentExamController;
use Illuminate\Support\Facades\Route;

Route::prefix('v1')->group(function () {
    Route::post('/auth/student/login', [AuthController::class, 'studentLogin']);
    Route::post('/auth/admin/login', [AuthController::class, 'adminLogin']);

    Route::middleware('auth:sanctum')->group(function () {
        Route::get('/auth/me', [AuthController::class, 'me']);
        Route::post('/auth/logout', [AuthController::class, 'logout']);

        Route::prefix('student')->middleware('role:student')->group(function () {
            Route::get('/exams/active', [StudentExamController::class, 'activeExamList']);
            Route::get('/sessions/active', [StudentExamController::class, 'activeSession']);
            Route::post('/exams/{exam}/entry-code/verify', [StudentExamController::class, 'verifyEntryCode']);
            Route::post('/sessions/{session}/exit-code/verify', [StudentExamController::class, 'verifyExitCode']);
            Route::post('/sessions/{session}/violations', [StudentExamController::class, 'logViolation']);
        });

        Route::prefix('admin')->middleware('role:admin')->group(function () {
            Route::get('/dashboard/summary', [AdminMonitoringController::class, 'dashboardSummary']);
            Route::get('/sessions/active', [AdminMonitoringController::class, 'activeSessions']);
            Route::get('/violations', [AdminMonitoringController::class, 'violations']);

            Route::get('/exams', [AdminExamController::class, 'index']);
            Route::post('/exams', [AdminExamController::class, 'store']);
            Route::put('/exams/{exam}', [AdminExamController::class, 'update']);
            Route::put('/exams/{exam}/codes', [AdminExamController::class, 'updateCodes']);

            Route::get('/config', [AppConfigController::class, 'show']);
            Route::put('/config', [AppConfigController::class, 'update']);
        });
    });
});

