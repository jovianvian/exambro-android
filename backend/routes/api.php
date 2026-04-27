<?php

use App\Http\Controllers\Api\AdminAuthApiController;
use App\Http\Controllers\Api\AdminDashboardApiController;
use App\Http\Controllers\Api\AdminExamController;
use App\Http\Controllers\Api\AdminExamCodeApiController;
use App\Http\Controllers\Api\AdminMonitoringController;
use App\Http\Controllers\Api\AppConfigController;
use App\Http\Controllers\Api\AuthController;
use App\Http\Controllers\Api\ConfigApiController;
use App\Http\Controllers\Api\ExamSessionApiController;
use App\Http\Controllers\Api\StudentExamController;
use App\Http\Controllers\Api\ViolationApiController;
use Illuminate\Support\Facades\Route;

/*
|--------------------------------------------------------------------------
| SPH Exam Browser API (Primary Contract)
|--------------------------------------------------------------------------
| Endpoints below follow the requested /api/... contract for Android app
| integration. Old /api/v1/... endpoints remain available for compatibility.
*/

Route::post('/admin/login', [AdminAuthApiController::class, 'login']);

Route::get('/config/whitelist-domains', [ConfigApiController::class, 'whitelistDomains']);
Route::get('/config/exam-url-patterns', [ConfigApiController::class, 'examUrlPatterns']);

Route::middleware('auth:sanctum')->group(function () {
    Route::post('/exams/verify-entry-code', [ExamSessionApiController::class, 'verifyEntryCode']);
    Route::post('/exams/verify-exit-code', [ExamSessionApiController::class, 'verifyExitCode']);
    Route::post('/exams/start-session', [ExamSessionApiController::class, 'startSession']);
    Route::post('/exams/end-session', [ExamSessionApiController::class, 'endSession']);
    Route::post('/violations/log', [ViolationApiController::class, 'log']);

    Route::middleware('role:admin')->prefix('admin')->group(function () {
        Route::get('/dashboard', [AdminDashboardApiController::class, 'index']);
        Route::get('/violations', [ViolationApiController::class, 'adminIndex']);
        Route::patch('/exams/{id}/entry-code', [AdminExamCodeApiController::class, 'patchEntryCode']);
        Route::patch('/exams/{id}/exit-code', [AdminExamCodeApiController::class, 'patchExitCode']);
    });
});

/*
|--------------------------------------------------------------------------
| Legacy v1 API (Backward Compatibility)
|--------------------------------------------------------------------------
*/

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
