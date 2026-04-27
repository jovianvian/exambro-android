<?php

namespace App\Services;

use App\Models\UrlPatternConfig;
use App\Models\WhitelistDomain;

class AppConfigService
{
    public function getWhitelistDomains(): array
    {
        return WhitelistDomain::query()
            ->where('is_active', true)
            ->orderBy('domain')
            ->get(['id', 'uuid', 'domain', 'notes'])
            ->toArray();
    }

    public function getExamUrlPatterns(): array
    {
        return UrlPatternConfig::query()
            ->where('is_active', true)
            ->orderBy('name')
            ->get([
                'id',
                'uuid',
                'name',
                'pattern',
                'is_regex',
                'is_exam_entry_point',
                'description',
            ])
            ->toArray();
    }
}
