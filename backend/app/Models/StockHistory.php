<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class StockHistory extends Model
{
    public const string TYPE_PRODUCTION_IN = 'production_in';
    public const string TYPE_ORDER_RESERVED = 'order_reserved';
    public const string TYPE_ORDER_COMPLETED_OUT = 'order_completed_out';
    public const string TYPE_RESERVATION_RELEASED = 'reservation_released';
    public const string TYPE_ADJUSTMENT = 'adjustment';

    protected $fillable = [
        'variant_id',
        'type',
        'quantity_change',
        'physical_before',
        'physical_after',
        'reserved_before',
        'reserved_after',
        'reference_type',
        'reference_id',
        'note',
        'created_by',
    ];

    protected function casts(): array
    {
        return [
            'quantity_change' => 'integer',
            'physical_before' => 'integer',
            'physical_after' => 'integer',
            'reserved_before' => 'integer',
            'reserved_after' => 'integer',
            'reference_id' => 'integer',
        ];
    }

    public function variant(): BelongsTo
    {
        return $this->belongsTo(ProductVariant::class, 'variant_id');
    }

    public function creator(): BelongsTo
    {
        return $this->belongsTo(User::class, 'created_by');
    }
}
