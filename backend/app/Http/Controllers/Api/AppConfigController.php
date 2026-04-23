<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\UpdateAppConfigRequest;
use App\Models\AppConfig;
use Illuminate\Http\Request;

class AppConfigController extends Controller
{
    public function show()
    {
        $configs = AppConfig::query()->pluck('value', 'key');

        return response()->json([
            'data' => $configs,
        ]);
    }

    public function update(UpdateAppConfigRequest $request)
    {
        $payload = $request->validated();

        foreach ($payload as $key => $value) {
            AppConfig::query()->updateOrCreate(
                ['key' => $key],
                ['value' => $value],
            );
        }

        return response()->json([
            'message' => 'Konfigurasi berhasil diperbarui.',
        ]);
    }
}
