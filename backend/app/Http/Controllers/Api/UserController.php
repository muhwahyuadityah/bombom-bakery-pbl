<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\SecurityAuditLog;
use App\Models\User;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Validation\Rule;
use Illuminate\Validation\Rules\Password;

class UserController extends Controller
{
    public function index(): JsonResponse
    {
        return response()->json([
            'data' => User::query()
                ->select(['id', 'name', 'email', 'role', 'is_active', 'created_at'])
                ->orderBy('id')
                ->get(),
        ]);
    }

    public function store(Request $request): JsonResponse
    {
        $data = $request->validate([
            'name' => ['required', 'string', 'max:120'],
            'email' => ['required', 'email', 'max:160', 'unique:users,email'],
            'password' => ['required', Password::min(8)],
            'role' => ['sometimes', Rule::in([User::ROLE_ADMIN, User::ROLE_SUPERADMIN])],
        ]);

        $user = User::create([
            'name' => $data['name'],
            'email' => strtolower($data['email']),
            'password' => $data['password'],
            'role' => $data['role'] ?? User::ROLE_ADMIN,
            'is_active' => true,
        ]);

        SecurityAuditLog::record('user_created', $request, $request->user(), details: [
            'target_user_id' => $user->id,
            'target_role' => $user->role,
        ]);

        return response()->json([
            'data' => $user->only(['id', 'name', 'email', 'role', 'is_active']),
        ], 201);
    }

    public function update(Request $request, User $user): JsonResponse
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

        $user->update($data);

        if (array_key_exists('is_active', $data) && $data['is_active'] === false) {
            $user->tokens()->delete();
        }

        SecurityAuditLog::record('user_updated', $request, $request->user(), details: [
            'target_user_id' => $user->id,
            'changes' => array_keys($data),
        ]);

        return response()->json([
            'data' => $user->only(['id', 'name', 'email', 'role', 'is_active']),
        ]);
    }
}
