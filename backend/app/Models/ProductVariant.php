<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Casts\Attribute;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;
use Illuminate\Database\Eloquent\SoftDeletes;

class ProductVariant extends Model
{
    use SoftDeletes;

    protected $fillable = [
        'product_id',
        'sku',
        'name',
        'image_path',
        'physical_stock',
        'reserved_stock',
        'minimum_stock',
        'is_active',
    ];

    protected $appends = ['available_stock', 'is_low_stock', 'image_url'];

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

    protected function imageUrl(): Attribute
    {
        return Attribute::get(function (): ?string {
            if ($this->image_path) {
                return '/storage/'.ltrim($this->image_path, '/');
            }

            return $this->relationLoaded('product') ? $this->product?->image_url : null;
        });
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

    public function orderItems(): HasMany
    {
        return $this->hasMany(OrderItem::class, 'variant_id');
    }
}
