<?php

use Illuminate\Foundation\Application;
use Illuminate\Foundation\Configuration\Exceptions;
use Illuminate\Foundation\Configuration\Middleware;
use App\Http\Middleware\EnsureRole;
use App\Support\ApiResponse;
use Illuminate\Auth\Access\AuthorizationException;
use Illuminate\Auth\AuthenticationException;
use Illuminate\Database\Eloquent\ModelNotFoundException;
use Illuminate\Validation\ValidationException;
use Illuminate\Support\Facades\Log;
use Symfony\Component\HttpFoundation\Response;

return Application::configure(basePath: dirname(__DIR__))
    ->withRouting(
        web: __DIR__.'/../routes/web.php',
        api: __DIR__.'/../routes/api.php',
        commands: __DIR__.'/../routes/console.php',
        health: '/up',
    )
    ->withMiddleware(function (Middleware $middleware): void {
        $middleware->alias([
            'role' => EnsureRole::class,
        ]);
    })
    ->withExceptions(function (Exceptions $exceptions): void {
        $exceptions->render(function (ValidationException $e, $request) {
            if (!$request->is('api/*')) {
                return null;
            }

            Log::warning('API validation failed', [
                'path' => $request->path(),
                'errors' => $e->errors(),
            ]);

            return ApiResponse::error(
                message: 'Validation failed.',
                status: Response::HTTP_UNPROCESSABLE_ENTITY,
                errors: $e->errors(),
            );
        });

        $exceptions->render(function (AuthenticationException $e, $request) {
            if (!$request->is('api/*')) {
                return null;
            }

            Log::notice('API unauthenticated access attempt', [
                'path' => $request->path(),
            ]);

            return ApiResponse::error(
                message: 'Unauthenticated.',
                status: Response::HTTP_UNAUTHORIZED,
            );
        });

        $exceptions->render(function (AuthorizationException $e, $request) {
            if (!$request->is('api/*')) {
                return null;
            }

            Log::notice('API forbidden access attempt', [
                'path' => $request->path(),
            ]);

            return ApiResponse::error(
                message: 'Forbidden.',
                status: Response::HTTP_FORBIDDEN,
            );
        });

        $exceptions->render(function (ModelNotFoundException $e, $request) {
            if (!$request->is('api/*')) {
                return null;
            }

            Log::info('API resource not found', [
                'path' => $request->path(),
            ]);

            return ApiResponse::error(
                message: 'Resource not found.',
                status: Response::HTTP_NOT_FOUND,
            );
        });

        $exceptions->render(function (\Throwable $e, $request) {
            if (!$request->is('api/*')) {
                return null;
            }

            Log::error('Unhandled API exception', [
                'path' => $request->path(),
                'exception' => $e::class,
                'message' => $e->getMessage(),
            ]);

            return ApiResponse::error(
                message: config('app.debug') ? $e->getMessage() : 'Internal server error.',
                status: Response::HTTP_INTERNAL_SERVER_ERROR,
            );
        });
    })->create();
