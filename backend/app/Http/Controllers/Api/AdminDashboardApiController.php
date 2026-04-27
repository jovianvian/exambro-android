<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Services\AdminDashboardService;
use App\Support\ApiResponse;

class AdminDashboardApiController extends Controller
{
    public function __construct(private readonly AdminDashboardService $dashboardService)
    {
    }

    public function index()
    {
        $data = $this->dashboardService->summary();

        return ApiResponse::success($data, 'Admin dashboard summary fetched.');
    }
}
