<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\ProductVariant;
use App\Models\SecurityAuditLog;
use App\Models\StockHistory;
use App\Services\StockService;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class InventoryController extends Controller
{
    public function __construct(private readonly StockService $stockService) {}

    public function index(Request $request): JsonResponse
    {
        $query = ProductVariant::query()
            ->with('product:id,name,category,is_active')
            ->orderBy('product_id')
            ->orderBy('name');

        if ($request->boolean('low_stock_only', false)) {
            $query->whereRaw('(physical_stock - reserved_stock) <= minimum_stock');
        }

        if ($request->filled('search')) {
            $term = '%'.$request->string('search').'%';
            $query->where(function ($q) use ($term) {
                $q->where('name', 'like', $term)
                    ->orWhere('sku', 'like', $term)
                    ->orWhereHas('product', fn ($pq) => $pq->where('name', 'like', $term));
            });
        }

        return response()->json(['data' => $query->get()]);
    }

    public function histories(Request $request): JsonResponse
    {
        $query = StockHistory::query()
            ->with(['variant.product:id,name', 'creator:id,name'])
            ->latest();

        if ($request->filled('variant_id')) {
            $query->where('variant_id', $request->integer('variant_id'));
        }

        return response()->json(['data' => $query->limit(100)->get()]);
    }

    public function recordProduction(Request $request, ProductVariant $variant): JsonResponse
    {
        $data = $request->validate([
            'quantity' => ['required', 'integer', 'min:1', 'max:100000'],
            'note' => ['nullable', 'string', 'max:255'],
        ]);

        $updated = $this->stockService->recordProduction(
            variantId: $variant->id,
            quantity: $data['quantity'],
            userId: $request->user()->id,
            note: $data['note'] ?? null,
        );

        return response()->json(['data' => $updated]);
    }

    public function adjust(Request $request, ProductVariant $variant): JsonResponse
    {
        $data = $request->validate([
            'physical_stock' => ['required', 'integer', 'min:0', 'max:100000'],
            'note' => ['required', 'string', 'max:255'],
        ]);

        $before = $variant->physical_stock;
        $updated = $this->stockService->adjustStock(
            variantId: $variant->id,
            newPhysicalStock: $data['physical_stock'],
            userId: $request->user()->id,
            note: $data['note'],
        );

        SecurityAuditLog::record('stock_adjusted', $request, $request->user(), details: [
            'variant_id' => $variant->id,
            'physical_before' => $before,
            'physical_after' => $updated->physical_stock,
            'note' => $data['note'],
        ]);

        return response()->json(['data' => $updated]);
    }
}
