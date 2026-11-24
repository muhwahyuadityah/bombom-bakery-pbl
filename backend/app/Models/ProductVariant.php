<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Casts\Attribute;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;

class ProductVariant extends Model
{
    protected $fillable = [
        'product_id',
        'sku',
        'name',
        'physical_stock',
        'reserved_stock',
        'minimum_stock',
        'is_active',
    ];

    protected $appends = ['available_stock', 'is_low_stock'];

    protected function casts(): array
    {
        return [
            'physical_stock' => 'integer',
            'reserved_stock' => 'integer',
            'minimum_stock' => 'integer',
            'is_active' => 'boolean',
        ];
    }

    protected function availableStock(): Attribute
    {
        return Attribute::get(fn (): int => $this->physical_stock - $this->reserved_stock);
    }

    protected function isLowStock(): Attribute
    {
        return Attribute::get(fn (): bool => $this->available_stock <= $this->minimum_stock);
    }

    public function product(): BelongsTo
    {
        return $this->belongsTo(Product::class);
    }

    public function channelPrices(): HasMany
    {
        return $this->hasMany(ChannelPrice::class, 'variant_id');
    }

    public function stockHistories(): HasMany
    {
        return $this->hasMany(StockHistory::class, 'variant_id');
    }
}
