<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Services\AppConfigService;
use App\Support\ApiResponse;

class ConfigApiController extends Controller
{
    public function __construct(private readonly AppConfigService $configService)
    {
    }

    public function whitelistDomains()
    {
        $domains = $this->configService->getWhitelistDomains();

        return ApiResponse::success([
            'whitelist_domains' => $domains,
        ], 'Whitelist domains fetched.');
    }

    public function examUrlPatterns()
    {
        $patterns = $this->configService->getExamUrlPatterns();

        return ApiResponse::success([
            'exam_url_patterns' => $patterns,
        ], 'Exam URL patterns fetched.');
    }
}
