<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\ChannelPrice;
use App\Models\Order;
use App\Models\ProductVariant;
use App\Models\SalesChannel;
use App\Models\SecurityAuditLog;
use App\Services\StockService;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Str;
use Illuminate\Validation\Rule;
use Illuminate\Validation\ValidationException;

class OrderController extends Controller
{
    public function __construct(private readonly StockService $stockService) {}

    public function index(Request $request): JsonResponse
    {
        $query = Order::query()
            ->with(['channel:id,code,name', 'items', 'creator:id,name'])
            ->latest();

        if ($request->filled('status')) {
            $query->where('status', $request->string('status'));
        }
        if ($request->filled('channel_id')) {
            $query->where('channel_id', $request->integer('channel_id'));
        }
        if ($request->filled('search')) {
            $term = '%'.$request->string('search').'%';
            $query->where(function ($q) use ($term) {
                $q->where('order_number', 'like', $term)
                    ->orWhere('customer_name', 'like', $term)
                    ->orWhere('customer_contact', 'like', $term);
            });
        }

        return response()->json(['data' => $query->limit(100)->get()]);
    }

    public function store(Request $request): JsonResponse
    {
        $data = $request->validate([
            'channel_id' => ['required', 'integer', 'exists:sales_channels,id'],
            'customer_name' => ['nullable', 'string', 'max:120'],
            'customer_contact' => ['nullable', 'string', 'max:80'],
            'payment_method' => ['required', 'in:cash,transfer,qris,platform'],
            'notes' => ['nullable', 'string', 'max:500'],
            'confirm_immediately' => ['sometimes', 'boolean'],
            'items' => ['required', 'array', 'min:1'],
            'items.*.variant_id' => ['required', 'integer', Rule::exists('product_variants', 'id')->whereNull('deleted_at')],
            'items.*.quantity' => ['required', 'integer', 'min:1', 'max:10000'],
        ]);

        $channel = SalesChannel::query()->findOrFail($data['channel_id']);
        if (! $channel->is_active) {
            throw ValidationException::withMessages(['channel_id' => ['Kanal penjualan sedang nonaktif.']]);
        }

        $order = DB::transaction(function () use ($data, $channel, $request): Order {
            $variantIds = collect($data['items'])->pluck('variant_id')->unique()->all();
            $variants = ProductVariant::query()
                ->with('product')
                ->whereIn('id', $variantIds)
                ->get()
                ->keyBy('id');

            $prices = ChannelPrice::query()
                ->where('channel_id', $channel->id)
                ->whereIn('variant_id', $variantIds)
                ->pluck('price', 'variant_id');

            $lineItems = [];
            $totalAmount = 0;

            foreach ($data['items'] as $row) {
                $variant = $variants->get($row['variant_id']);
                if (! $variant || ! $variant->is_active || ! $variant->product?->is_active) {
                    throw ValidationException::withMessages([
                        'items' => ["Varian {$variant?->name} tidak aktif."],
                    ]);
                }

                $unitPrice = $prices->get($variant->id);
                if ($unitPrice === null) {
                    throw ValidationException::withMessages([
                        'items' => ["Harga kanal {$channel->name} untuk {$variant->name} belum diatur."],
                    ]);
                }

                $lineTotal = (int) $unitPrice * (int) $row['quantity'];
                $totalAmount += $lineTotal;

                $lineItems[] = [
                    'variant_id' => $variant->id,
                    'product_name_snapshot' => $variant->product->name,
                    'variant_name_snapshot' => $variant->name,
                    'quantity' => (int) $row['quantity'],
                    'unit_price' => (int) $unitPrice,
                    'line_total' => $lineTotal,
                ];
            }

            $order = Order::create([
                'order_number' => 'BB-'.now()->format('Ymd').'-'.strtoupper(Str::random(4)),
                'channel_id' => $channel->id,
                'customer_name' => $data['customer_name'] ?? null,
                'customer_contact' => $data['customer_contact'] ?? null,
                'status' => Order::STATUS_PENDING,
                'payment_method' => $data['payment_method'],
                'total_amount' => $totalAmount,
                'notes' => $data['notes'] ?? null,
                'created_by' => $request->user()->id,
                'updated_by' => $request->user()->id,
            ]);

            $order->items()->createMany($lineItems);

            if ($data['confirm_immediately'] ?? false) {
                return $this->stockService->confirmOrder($order->id, $request->user()->id);
            }

            return $order->load(['channel:id,code,name', 'items']);
        });

        return response()->json(['data' => $order], 201);
    }

    public function show(Order $order): JsonResponse
    {
        return response()->json([
            'data' => $order->load(['channel:id,code,name', 'items.variant', 'creator:id,name']),
        ]);
    }

    public function confirm(Request $request, Order $order): JsonResponse
    {
        return response()->json([
            'data' => $this->stockService->confirmOrder($order->id, $request->user()->id),
        ]);
    }

    public function complete(Request $request, Order $order): JsonResponse
    {
        return response()->json([
            'data' => $this->stockService->completeOrder($order->id, $request->user()->id),
        ]);
    }

    public function cancel(Request $request, Order $order): JsonResponse
    {
        $cancelled = $this->stockService->cancelOrder($order->id, $request->user()->id);

        SecurityAuditLog::record('order_cancelled', $request, $request->user(), details: [
            'order_id' => $cancelled->id,
            'order_number' => $cancelled->order_number,
        ]);

        return response()->json(['data' => $cancelled]);
    }
}
