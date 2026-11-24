<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Http\Request;

class SecurityAuditLog extends Model
{
    public $timestamps = false;

    protected $fillable = [
        'user_id',
        'email',
        'event',
        'ip_address',
        'user_agent',
        'path',
        'details',
        'created_at',
    ];

    protected function casts(): array
    {
        return [
            'details' => 'array',
            'created_at' => 'datetime',
        ];
    }

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class);
    }

    public static function record(
        string $event,
        ?Request $request = null,
        ?User $user = null,
        ?string $email = null,
        array $details = [],
    ): void {
        self::create([
            'user_id' => $user?->id ?? $request?->user()?->id,
            'email' => $email ?? $user?->email ?? $request?->user()?->email,
            'event' => $event,
            'ip_address' => $request?->ip(),
            'user_agent' => $request ? substr((string) $request->userAgent(), 0, 255) : null,
            'path' => $request?->path(),
            'details' => $details === [] ? null : $details,
            'created_at' => now(),
        ]);
    }
}
