<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\SecurityAuditLog;
use App\Models\User;
use App\Services\FirebaseAuthService;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Hash;
use Throwable;

class AuthController extends Controller
{
    public function login(Request $request): JsonResponse
    {
        if (! config('auth.password_login_enabled', true)) {
            SecurityAuditLog::record('password_login_disabled', $request);

            return response()->json([
                'message' => 'Login langsung dinonaktifkan. Gunakan Firebase Authentication.',
            ], 403);
        }

        $credentials = $request->validate([
            'email' => ['required', 'email'],
            'password' => ['required', 'string'],
            'device_name' => ['nullable', 'string', 'max:80'],
        ]);

        $email = strtolower($credentials['email']);
        $user = User::query()->whereRaw('LOWER(email) = ?', [$email])->first();

        if (! $user || ! Hash::check($credentials['password'], $user->password)) {
            SecurityAuditLog::record('login_failed', $request, $user, $email);

            return response()->json(['message' => 'Email atau kata sandi salah.'], 401);
        }

        if (! $user->is_active) {
            SecurityAuditLog::record('login_blocked_inactive', $request, $user, $email);

            return response()->json(['message' => 'Akun Anda sedang dinonaktifkan. Hubungi Superadmin.'], 403);
        }

        $tokenName = $credentials['device_name'] ?? 'android-client';
        $token = $user->createToken($tokenName)->plainTextToken;

        SecurityAuditLog::record('login_success', $request, $user);

        return response()->json([
            'token' => $token,
            'user' => [
                'id' => $user->id,
                'name' => $user->name,
                'email' => $user->email,
                'role' => $user->role,
                'firebase_uid' => $user->firebase_uid,
            ],
        ]);
    }

    public function firebaseLogin(Request $request, FirebaseAuthService $firebase): JsonResponse
    {
        $data = $request->validate([
            'id_token' => ['required', 'string'],
            'device_name' => ['nullable', 'string', 'max:80'],
        ]);

        try {
            $verified = $firebase->verifyIdToken($data['id_token']);
        } catch (Throwable $e) {
            SecurityAuditLog::record('firebase_login_failed', $request, details: [
                'reason' => $e->getMessage(),
            ]);

            return response()->json([
                'message' => 'Token autentikasi Firebase tidak valid atau sudah kedaluwarsa.',
            ], 401);
        }

        $user = User::query()
            ->where('firebase_uid', $verified['uid'])
            ->orWhereRaw('LOWER(email) = ?', [$verified['email']])
            ->first();

        if (! $user) {
            SecurityAuditLog::record('firebase_login_unregistered', $request, email: $verified['email'], details: [
                'firebase_uid' => $verified['uid'],
            ]);

            return response()->json([
                'message' => 'Akun belum terdaftar di sistem internal Bombom Bakery. Hubungi Superadmin.',
            ], 403);
        }

        if (! $user->is_active) {
            SecurityAuditLog::record('login_blocked_inactive', $request, $user, $user->email);

            return response()->json([
                'message' => 'Akun Anda sedang dinonaktifkan. Hubungi Superadmin.',
            ], 403);
        }

        if ($user->firebase_uid !== $verified['uid']) {
            $user->forceFill(['firebase_uid' => $verified['uid']])->save();
        }

        $tokenName = $data['device_name'] ?? 'android-firebase';
        $token = $user->createToken($tokenName)->plainTextToken;

        SecurityAuditLog::record('firebase_login_success', $request, $user, details: [
            'firebase_uid' => $verified['uid'],
        ]);

        return response()->json([
            'token' => $token,
            'user' => [
                'id' => $user->id,
                'name' => $user->name,
                'email' => $user->email,
                'role' => $user->role,
                'firebase_uid' => $user->firebase_uid,
            ],
        ]);
    }

    public function me(Request $request): JsonResponse
    {
        $user = $request->user();

        return response()->json([
            'user' => [
                'id' => $user->id,
                'name' => $user->name,
                'email' => $user->email,
                'role' => $user->role,
                'is_active' => $user->is_active,
            ],
        ]);
    }

    public function logout(Request $request): JsonResponse
    {
        $user = $request->user();
        $user->currentAccessToken()?->delete();

        SecurityAuditLog::record('logout', $request, $user);

        return response()->json(['message' => 'Berhasil keluar.']);
    }
}
