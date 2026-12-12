<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\SecurityAuditLog;
use App\Models\User;
use App\Services\FirebaseAuthService;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Validation\Rule;
use Illuminate\Validation\Rules\Password;
use Throwable;

class UserController extends Controller
{
    public function index(): JsonResponse
    {
        return response()->json([
            'data' => User::query()
                ->select(['id', 'firebase_uid', 'name', 'email', 'role', 'is_active', 'created_at'])
                ->orderBy('id')
                ->get(),
        ]);
    }

    public function store(Request $request, FirebaseAuthService $firebase): JsonResponse
    {
        $data = $request->validate([
            'name' => ['required', 'string', 'max:120'],
            'email' => ['required', 'email', 'max:160', 'unique:users,email'],
            'password' => ['required', Password::min(8)],
            'role' => ['sometimes', Rule::in([User::ROLE_ADMIN, User::ROLE_SUPERADMIN])],
        ]);

        $email = strtolower($data['email']);

        try {
            $firebaseUid = $firebase->provisionUser($email, $data['password'], $data['name']);
        } catch (Throwable $e) {
            return response()->json([
                'message' => 'Gagal menyinkronkan akun ke Firebase Auth: '.$e->getMessage(),
            ], 422);
        }

        $user = User::create([
            'firebase_uid' => $firebaseUid,
            'name' => $data['name'],
            'email' => $email,
            'password' => $data['password'],
            'role' => $data['role'] ?? User::ROLE_ADMIN,
            'is_active' => true,
        ]);

        SecurityAuditLog::record('user_created', $request, $request->user(), details: [
            'target_user_id' => $user->id,
            'target_role' => $user->role,
            'firebase_uid' => $firebaseUid,
        ]);

        return response()->json([
            'data' => $user->only(['id', 'firebase_uid', 'name', 'email', 'role', 'is_active']),
        ], 201);
    }

    public function update(Request $request, User $user, FirebaseAuthService $firebase): JsonResponse
    {
        $data = $request->validate([
            'name' => ['sometimes', 'string', 'max:120'],
            'role' => ['sometimes', Rule::in([User::ROLE_ADMIN, User::ROLE_SUPERADMIN])],
            'is_active' => ['sometimes', 'boolean'],
            'password' => ['sometimes', Password::min(8)],
        ]);

        if ($request->user()->id === $user->id) {
            if (array_key_exists('is_active', $data) && $data['is_active'] === false) {
                return response()->json(['message' => 'Tidak dapat menonaktifkan akun sendiri.'], 422);
            }
            if (array_key_exists('role', $data) && $data['role'] !== $user->role) {
                return response()->json(['message' => 'Tidak dapat mengubah peran akun sendiri.'], 422);
            }
        }

        try {
            $resolvedUid = $firebase->syncUser($user->email, $user->firebase_uid, $data);
        } catch (Throwable $e) {
            return response()->json([
                'message' => 'Gagal menyinkronkan perubahan akun ke Firebase Auth: '.$e->getMessage(),
            ], 422);
        }

        $updatePayload = $data;
        if ($resolvedUid && $user->firebase_uid !== $resolvedUid) {
            $updatePayload['firebase_uid'] = $resolvedUid;
        }

        $user->update($updatePayload);

        if (array_key_exists('is_active', $data) && $data['is_active'] === false) {
            $user->tokens()->delete();
        }

        SecurityAuditLog::record('user_updated', $request, $request->user(), details: [
            'target_user_id' => $user->id,
            'changes' => array_keys($data),
        ]);

        return response()->json([
            'data' => $user->only(['id', 'firebase_uid', 'name', 'email', 'role', 'is_active']),
        ]);
    }
}
