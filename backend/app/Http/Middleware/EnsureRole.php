<?php

namespace App\Http\Middleware;

use App\Models\SecurityAuditLog;
use Closure;
use Illuminate\Http\Request;
use Symfony\Component\HttpFoundation\Response;

class EnsureRole
{
    public function handle(Request $request, Closure $next, string ...$roles): Response
    {
        $user = $request->user();

        if (! $user || ! $user->is_active) {
            return response()->json(['message' => 'Akun tidak aktif atau belum terautentikasi.'], 401);
        }

        if ($roles !== [] && ! in_array($user->role, $roles, true)) {
            SecurityAuditLog::record('access_denied', $request, $user, details: [
                'required_roles' => $roles,
                'actual_role' => $user->role,
            ]);

            return response()->json(['message' => 'Akses ditolak untuk peran Anda.'], 403);
        }

        return $next($request);
    }
}
