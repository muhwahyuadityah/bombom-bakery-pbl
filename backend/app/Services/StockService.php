<?php

namespace App\Services;

use App\Models\Order;
use App\Models\ProductVariant;
use App\Models\StockHistory;
use Illuminate\Support\Collection;
use Illuminate\Support\Facades\DB;
use Illuminate\Validation\ValidationException;

class StockService
{
    public function recordProduction(int $variantId, int $quantity, int $userId, ?string $note = null): ProductVariant
    {
        if ($quantity <= 0) {
            throw ValidationException::withMessages(['quantity' => ['Jumlah produksi harus lebih dari 0.']]);
        }

        return DB::transaction(function () use ($variantId, $quantity, $userId, $note): ProductVariant {
            $variant = ProductVariant::query()->lockForUpdate()->findOrFail($variantId);
            $physicalBefore = $variant->physical_stock;
            $reservedBefore = $variant->reserved_stock;

            $variant->physical_stock += $quantity;
            $variant->save();

            $this->logHistory(
                variant: $variant,
                type: StockHistory::TYPE_PRODUCTION_IN,
                quantityChange: $quantity,
                physicalBefore: $physicalBefore,
                reservedBefore: $reservedBefore,
                referenceType: 'production',
                referenceId: null,
                note: $note ?? 'Penambahan stok hasil produksi',
                userId: $userId,
            );

            return $variant->fresh('product');
        });
    }

    public function adjustStock(int $variantId, int $newPhysicalStock, int $userId, string $note): ProductVariant
    {
        return DB::transaction(function () use ($variantId, $newPhysicalStock, $userId, $note): ProductVariant {
            $variant = ProductVariant::query()->lockForUpdate()->findOrFail($variantId);

            if ($newPhysicalStock < $variant->reserved_stock) {
                throw ValidationException::withMessages([
                    'physical_stock' => ["Stok fisik tidak boleh kurang dari stok dipesan ({$variant->reserved_stock})."],
                ]);
            }

            $physicalBefore = $variant->physical_stock;
            $reservedBefore = $variant->reserved_stock;
            $delta = $newPhysicalStock - $physicalBefore;

            $variant->physical_stock = $newPhysicalStock;
            $variant->save();

            $this->logHistory(
                variant: $variant,
                type: StockHistory::TYPE_ADJUSTMENT,
                quantityChange: $delta,
                physicalBefore: $physicalBefore,
                reservedBefore: $reservedBefore,
                referenceType: 'adjustment',
                referenceId: null,
                note: $note,
                userId: $userId,
            );

            return $variant->fresh('product');
        });
    }

    public function confirmOrder(int $orderId, int $userId): Order
    {
        return DB::transaction(function () use ($orderId, $userId): Order {
            $order = Order::query()->with('items')->lockForUpdate()->findOrFail($orderId);

            if ($order->status !== Order::STATUS_PENDING || $order->stock_allocated) {
                throw ValidationException::withMessages([
                    'status' => ['Hanya pesanan berstatus Menunggu yang dapat dikonfirmasi.'],
                ]);
            }

            $neededByVariant = $this->aggregateQuantities($order);
            $variants = $this->lockVariants($neededByVariant->keys()->all());

            foreach ($neededByVariant as $variantId => $qty) {
                $variant = $variants->get($variantId);
                if (! $variant || ! $variant->is_active) {
                    throw ValidationException::withMessages([
                        'items' => ['Varian produk tidak ditemukan atau sudah dinonaktifkan.'],
                    ]);
                }
                if ($variant->available_stock < $qty) {
                    throw ValidationException::withMessages([
                        'stock' => ["Stok tersedia {$variant->name} tidak cukup (tersedia {$variant->available_stock}, diminta {$qty})."],
                    ]);
                }
            }

            foreach ($neededByVariant as $variantId => $qty) {
                $variant = $variants->get($variantId);
                $physicalBefore = $variant->physical_stock;
                $reservedBefore = $variant->reserved_stock;

                $variant->reserved_stock += $qty;
                $variant->save();

                $this->logHistory(
                    variant: $variant,
                    type: StockHistory::TYPE_ORDER_RESERVED,
                    quantityChange: -$qty,
                    physicalBefore: $physicalBefore,
                    reservedBefore: $reservedBefore,
                    referenceType: 'order',
                    referenceId: $order->id,
                    note: "Alokasi pesanan {$order->order_number}",
                    userId: $userId,
                );
            }

            $order->update([
                'status' => Order::STATUS_CONFIRMED,
                'stock_allocated' => true,
                'updated_by' => $userId,
                'confirmed_at' => now(),
            ]);

            return $order->fresh(['channel', 'items']);
        });
    }

    public function completeOrder(int $orderId, int $userId): Order
    {
        return DB::transaction(function () use ($orderId, $userId): Order {
            $order = Order::query()->with('items')->lockForUpdate()->findOrFail($orderId);

            if ($order->stock_deducted || $order->status === Order::STATUS_COMPLETED) {
                throw ValidationException::withMessages([
                    'status' => ['Pesanan ini sudah diselesaikan sebelumnya.'],
                ]);
            }

            if ($order->status !== Order::STATUS_CONFIRMED || ! $order->stock_allocated) {
                throw ValidationException::withMessages([
                    'status' => ['Pesanan harus dikonfirmasi terlebih dahulu sebelum diselesaikan.'],
                ]);
            }

            $neededByVariant = $this->aggregateQuantities($order);
            $variants = $this->lockVariants($neededByVariant->keys()->all());

            foreach ($neededByVariant as $variantId => $qty) {
                $variant = $variants->get($variantId);
                if (! $variant || $variant->physical_stock < $qty || $variant->reserved_stock < $qty) {
                    throw ValidationException::withMessages([
                        'stock' => ["Data stok {$variant?->name} tidak konsisten untuk penyelesaian pesanan."],
                    ]);
                }

                $physicalBefore = $variant->physical_stock;
                $reservedBefore = $variant->reserved_stock;

                $variant->physical_stock -= $qty;
                $variant->reserved_stock -= $qty;
                $variant->save();

                $this->logHistory(
                    variant: $variant,
                    type: StockHistory::TYPE_ORDER_COMPLETED_OUT,
                    quantityChange: -$qty,
                    physicalBefore: $physicalBefore,
                    reservedBefore: $reservedBefore,
                    referenceType: 'order',
                    referenceId: $order->id,
                    note: "Pesanan selesai {$order->order_number}",
                    userId: $userId,
                );
            }

            $order->update([
                'status' => Order::STATUS_COMPLETED,
                'stock_allocated' => false,
                'stock_deducted' => true,
                'updated_by' => $userId,
                'completed_at' => now(),
            ]);

            return $order->fresh(['channel', 'items']);
        });
    }

    public function cancelOrder(int $orderId, int $userId): Order
    {
        return DB::transaction(function () use ($orderId, $userId): Order {
            $order = Order::query()->with('items')->lockForUpdate()->findOrFail($orderId);

            if (in_array($order->status, [Order::STATUS_COMPLETED, Order::STATUS_CANCELLED], true)) {
                throw ValidationException::withMessages([
                    'status' => ['Pesanan yang sudah selesai atau dibatalkan tidak dapat dibatalkan lagi.'],
                ]);
            }

            if ($order->stock_allocated) {
                $neededByVariant = $this->aggregateQuantities($order);
                $variants = $this->lockVariants($neededByVariant->keys()->all());

                foreach ($neededByVariant as $variantId => $qty) {
                    $variant = $variants->get($variantId);
                    if (! $variant) {
                        continue;
                    }

                    $physicalBefore = $variant->physical_stock;
                    $reservedBefore = $variant->reserved_stock;
                    $releaseQty = min($qty, $variant->reserved_stock);

                    $variant->reserved_stock -= $releaseQty;
                    $variant->save();

                    $this->logHistory(
                        variant: $variant,
                        type: StockHistory::TYPE_RESERVATION_RELEASED,
                        quantityChange: $releaseQty,
                        physicalBefore: $physicalBefore,
                        reservedBefore: $reservedBefore,
                        referenceType: 'order',
                        referenceId: $order->id,
                        note: "Pembatalan pesanan {$order->order_number}",
                        userId: $userId,
                    );
                }
            }

            $order->update([
                'status' => Order::STATUS_CANCELLED,
                'stock_allocated' => false,
                'updated_by' => $userId,
                'cancelled_at' => now(),
            ]);

            return $order->fresh(['channel', 'items']);
        });
    }

    /**
     * @return Collection<int, int>
     */
    private function aggregateQuantities(Order $order): Collection
    {
        return $order->items
            ->filter(fn ($item) => $item->variant_id !== null)
            ->groupBy('variant_id')
            ->map(fn (Collection $group) => (int) $group->sum('quantity'));
    }

    /**
     * Lock variants in ascending ID order to avoid deadlocks under concurrent requests.
     *
     * @param  array<int, int>  $variantIds
     * @return Collection<int, ProductVariant>
     */
    private function lockVariants(array $variantIds): Collection
    {
        sort($variantIds);

        return ProductVariant::query()
            ->whereIn('id', $variantIds)
            ->orderBy('id')
            ->lockForUpdate()
            ->get()
            ->keyBy('id');
    }

    private function logHistory(
        ProductVariant $variant,
        string $type,
        int $quantityChange,
        int $physicalBefore,
        int $reservedBefore,
        ?string $referenceType,
        ?int $referenceId,
        string $note,
        int $userId,
    ): void {
        StockHistory::create([
            'variant_id' => $variant->id,
            'type' => $type,
            'quantity_change' => $quantityChange,
            'physical_before' => $physicalBefore,
            'physical_after' => $variant->physical_stock,
            'reserved_before' => $reservedBefore,
            'reserved_after' => $variant->reserved_stock,
            'reference_type' => $referenceType,
            'reference_id' => $referenceId,
            'note' => $note,
            'created_by' => $userId,
        ]);
    }
}
