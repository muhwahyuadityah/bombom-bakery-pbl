<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Order;
use App\Models\ProductVariant;
use Illuminate\Http\JsonResponse;

class DashboardController extends Controller
{
    public function index(): JsonResponse
    {
        $today = now()->toDateString();

        $todayOrdersCount = Order::query()->whereDate('created_at', $today)->count();
        $activeOrdersCount = Order::query()
            ->whereIn('status', [Order::STATUS_PENDING, Order::STATUS_CONFIRMED])
            ->count();
        $todaySalesAmount = (int) Order::query()
            ->where('status', Order::STATUS_COMPLETED)
            ->whereDate('completed_at', $today)
            ->sum('total_amount');

        $lowStockVariants = ProductVariant::query()
            ->with('product:id,name,category')
            ->where('is_active', true)
            ->whereRaw('(physical_stock - reserved_stock) <= minimum_stock')
            ->orderByRaw('(physical_stock - reserved_stock) asc')
            ->limit(10)
            ->get();

        $recentOrders = Order::query()
            ->with(['channel:id,code,name', 'items'])
            ->latest()
            ->limit(5)
            ->get();

        return response()->json([
            'today_orders_count' => $todayOrdersCount,
            'active_orders_count' => $activeOrdersCount,
            'today_sales_amount' => $todaySalesAmount,
            'low_stock_variants' => $lowStockVariants,
            'recent_orders' => $recentOrders,
        ]);
    }
}
