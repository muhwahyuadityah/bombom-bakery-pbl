<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\ChannelPrice;
use App\Models\Order;
use App\Models\Product;
use App\Models\ProductVariant;
use App\Models\SalesChannel;
use App\Models\SecurityAuditLog;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Storage;

class ProductController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $activeOnly = $request->boolean('active_only', false);
        $since = now()->subDays(30);

        $query = Product::query()
            ->with([
                'variants' => function ($q) use ($activeOnly, $since): void {
                    if ($activeOnly) {
                        $q->where('is_active', true);
                    }
                    $q->with([
                        'product:id,name,category,image_path',
                        'channelPrices.channel:id,code,name',
                    ])->withSum(['orderItems as sold_last_30d' => function ($sumQ) use ($since): void {
                        $sumQ->whereHas('order', function ($orderQ) use ($since): void {
                            $orderQ->where('status', '!=', Order::STATUS_CANCELLED)
                                ->where('created_at', '>=', $since);
                        });
                    }], 'quantity');
                },
            ])
            ->orderBy('name');

        if ($request->filled('category')) {
            $query->where('category', $request->string('category'));
        }
        if ($activeOnly) {
            $query->where('is_active', true);
        }

        return response()->json(['data' => $query->get()]);
    }

    public function storeProduct(Request $request): JsonResponse
    {
        $data = $request->validate([
            'name' => ['required', 'string', 'max:120'],
            'category' => ['required', 'string', 'max:80'],
            'is_active' => ['sometimes', 'boolean'],
        ]);

        $product = Product::create([
            'name' => $data['name'],
            'category' => $data['category'],
            'is_active' => $data['is_active'] ?? true,
        ]);

        return response()->json(['data' => $product->load('variants')], 201);
    }

    public function updateProduct(Request $request, Product $product): JsonResponse
    {
        $data = $request->validate([
            'name' => ['sometimes', 'string', 'max:120'],
            'category' => ['sometimes', 'string', 'max:80'],
            'is_active' => ['sometimes', 'boolean'],
        ]);

        $product->update($data);

        return response()->json(['data' => $product->fresh('variants')]);
    }

    public function storeVariant(Request $request, Product $product): JsonResponse
    {
        $data = $request->validate([
            'name' => ['required', 'string', 'max:120'],
            'sku' => ['nullable', 'string', 'max:60', 'unique:product_variants,sku'],
            'minimum_stock' => ['sometimes', 'integer', 'min:0'],
            'is_active' => ['sometimes', 'boolean'],
            'prices' => ['sometimes', 'array'],
            'prices.*.channel_id' => ['required_with:prices', 'integer', 'exists:sales_channels,id'],
            'prices.*.price' => ['required_with:prices', 'integer', 'min:0'],
        ]);

        $variant = DB::transaction(function () use ($product, $data): ProductVariant {
            $variant = $product->variants()->create([
                'name' => $data['name'],
                'sku' => $data['sku'] ?? null,
                'minimum_stock' => $data['minimum_stock'] ?? 5,
                'is_active' => $data['is_active'] ?? true,
            ]);

            foreach ($data['prices'] ?? [] as $row) {
                ChannelPrice::updateOrCreate(
                    ['variant_id' => $variant->id, 'channel_id' => $row['channel_id']],
                    ['price' => $row['price']],
                );
            }

            return $variant->load('channelPrices.channel:id,code,name');
        });

        return response()->json(['data' => $variant], 201);
    }

    public function updateVariant(Request $request, ProductVariant $variant): JsonResponse
    {
        $data = $request->validate([
            'name' => ['sometimes', 'string', 'max:120'],
            'sku' => ['nullable', 'string', 'max:60', 'unique:product_variants,sku,'.$variant->id],
            'minimum_stock' => ['sometimes', 'integer', 'min:0'],
            'is_active' => ['sometimes', 'boolean'],
        ]);

        $variant->update($data);

        return response()->json(['data' => $variant->fresh('channelPrices.channel:id,code,name')]);
    }

    public function updateChannelPrices(Request $request, ProductVariant $variant): JsonResponse
    {
        $data = $request->validate([
            'prices' => ['required', 'array', 'min:1'],
            'prices.*.channel_id' => ['required', 'integer', 'exists:sales_channels,id'],
            'prices.*.price' => ['required', 'integer', 'min:0'],
        ]);

        DB::transaction(function () use ($variant, $data): void {
            foreach ($data['prices'] as $row) {
                ChannelPrice::updateOrCreate(
                    ['variant_id' => $variant->id, 'channel_id' => $row['channel_id']],
                    ['price' => $row['price']],
                );
            }
        });

        SecurityAuditLog::record('price_updated', $request, $request->user(), details: [
            'variant_id' => $variant->id,
            'variant_name' => $variant->name,
            'channels_updated' => count($data['prices']),
        ]);

        return response()->json(['data' => $variant->fresh('channelPrices.channel:id,code,name')]);
    }

    public function uploadProductImage(Request $request, Product $product): JsonResponse
    {
        $path = $this->storeUploadedImage($request, $product->image_path, 'products');
        $product->update(['image_path' => $path]);

        return response()->json(['data' => $product->fresh('variants.channelPrices.channel:id,code,name')]);
    }

    public function uploadVariantImage(Request $request, ProductVariant $variant): JsonResponse
    {
        $path = $this->storeUploadedImage($request, $variant->image_path, 'products/variants');
        $variant->update(['image_path' => $path]);

        return response()->json(['data' => $variant->fresh(['product', 'channelPrices.channel:id,code,name'])]);
    }

    public function destroyProduct(Request $request, Product $product): JsonResponse
    {
        $details = ['product_id' => $product->id, 'product_name' => $product->name];

        DB::transaction(function () use ($product): void {
            $product->variants()->get()->each->delete();
            $product->delete();
        });

        SecurityAuditLog::record('product_deleted', $request, $request->user(), details: $details);

        return response()->json(['message' => 'Produk berhasil dihapus.']);
    }

    public function destroyVariant(Request $request, ProductVariant $variant): JsonResponse
    {
        $details = ['variant_id' => $variant->id, 'variant_name' => $variant->name];
        $variant->delete();

        SecurityAuditLog::record('variant_deleted', $request, $request->user(), details: $details);

        return response()->json(['message' => 'Varian berhasil dihapus.']);
    }

    private function storeUploadedImage(Request $request, ?string $oldPath, string $folder): string
    {
        $request->validate([
            'image' => ['required', 'image', 'mimes:jpg,jpeg,png,webp', 'max:2048'],
        ]);

        if ($oldPath) {
            Storage::disk('public')->delete($oldPath);
        }

        return $request->file('image')->store($folder, 'public');
    }

    public function channels(): JsonResponse
    {
        return response()->json([
            'data' => SalesChannel::query()->orderBy('id')->get(),
        ]);
    }

    public function storeChannel(Request $request): JsonResponse
    {
        $data = $request->validate([
            'code' => ['required', 'string', 'alpha_dash', 'max:40', 'unique:sales_channels,code'],
            'name' => ['required', 'string', 'max:80'],
            'is_active' => ['sometimes', 'boolean'],
        ]);

        $channel = SalesChannel::create([
            'code' => strtolower($data['code']),
            'name' => $data['name'],
            'is_active' => $data['is_active'] ?? true,
        ]);

        return response()->json(['data' => $channel], 201);
    }

    public function updateChannel(Request $request, SalesChannel $channel): JsonResponse
    {
        $data = $request->validate([
            'name' => ['sometimes', 'string', 'max:80'],
            'is_active' => ['sometimes', 'boolean'],
        ]);

        $channel->update($data);

        return response()->json(['data' => $channel->fresh()]);
    }
}
