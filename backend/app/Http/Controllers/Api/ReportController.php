<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Expense;
use App\Models\Order;
use App\Models\OrderItem;
use App\Models\SecurityAuditLog;
use App\Models\StockHistory;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Str;
use OpenSpout\Common\Entity\Row;
use OpenSpout\Writer\XLSX\Writer;
use Symfony\Component\HttpFoundation\BinaryFileResponse;

class ReportController extends Controller
{
    public function summary(Request $request): JsonResponse
    {
        [$from, $to] = $this->resolvePeriod($request);

        return response()->json($this->buildSummaryData($from, $to));
    }

    public function export(Request $request): BinaryFileResponse
    {
        [$from, $to] = $this->resolvePeriod($request);
        $summary = $this->buildSummaryData($from, $to);

        $orders = Order::query()
            ->with(['channel:id,name', 'creator:id,name'])
            ->where('status', Order::STATUS_COMPLETED)
            ->whereDate('completed_at', '>=', $from)
            ->whereDate('completed_at', '<=', $to)
            ->orderBy('completed_at')
            ->get();

        $expenses = Expense::query()
            ->with('creator:id,name')
            ->whereDate('expense_date', '>=', $from)
            ->whereDate('expense_date', '<=', $to)
            ->orderBy('expense_date')
            ->get();

        $stockHistories = StockHistory::query()
            ->with(['variant.product:id,name', 'creator:id,name'])
            ->whereDate('created_at', '>=', $from)
            ->whereDate('created_at', '<=', $to)
            ->orderBy('created_at')
            ->get();

        $dir = storage_path('app/private');
        if (! is_dir($dir)) {
            mkdir($dir, 0755, true);
        }
        $filePath = $dir.'/laporan-bombom-'.$from.'-'.$to.'-'.Str::random(6).'.xlsx';

        $writer = new Writer();
        $writer->openToFile($filePath);

        $writer->getCurrentSheet()->setName('Ringkasan');
        $writer->addRow(Row::fromValues(['Periode', "{$from} s/d {$to}"]));
        $writer->addRow(Row::fromValues(['Total Penjualan (Pesanan Selesai)', $summary['total_sales']]));
        $writer->addRow(Row::fromValues(['Total Pengeluaran Operasional', $summary['total_expenses']]));
        $writer->addRow(Row::fromValues(['Jumlah Pesanan Selesai', $summary['completed_orders_count']]));
        $writer->addRow(Row::fromValues([]));
        $writer->addRow(Row::fromValues(['Kanal', 'Jumlah Pesanan', 'Total Penjualan']));
        foreach ($summary['sales_by_channel'] as $row) {
            $writer->addRow(Row::fromValues([$row['channel_name'], (int) $row['orders_count'], (int) $row['total_sales']]));
        }

        $ordersSheet = $writer->addNewSheetAndMakeItCurrent();
        $ordersSheet->setName('Pesanan Selesai');
        $writer->addRow(Row::fromValues(['No. Pesanan', 'Tanggal Selesai', 'Kanal', 'Pelanggan', 'Metode Bayar', 'Total', 'Dicatat Oleh']));
        foreach ($orders as $order) {
            $writer->addRow(Row::fromValues([
                $order->order_number,
                $order->completed_at?->format('Y-m-d H:i') ?? '',
                $order->channel?->name ?? '',
                $order->customer_name ?? '-',
                $order->payment_method,
                $order->total_amount,
                $order->creator?->name ?? '',
            ]));
        }

        $expensesSheet = $writer->addNewSheetAndMakeItCurrent();
        $expensesSheet->setName('Pengeluaran');
        $writer->addRow(Row::fromValues(['Tanggal', 'Kategori', 'Keterangan', 'Nominal', 'Dicatat Oleh']));
        foreach ($expenses as $expense) {
            $writer->addRow(Row::fromValues([
                $expense->expense_date?->format('Y-m-d') ?? '',
                $expense->category,
                $expense->description,
                $expense->amount,
                $expense->creator?->name ?? '',
            ]));
        }

        $stockSheet = $writer->addNewSheetAndMakeItCurrent();
        $stockSheet->setName('Riwayat Stok');
        $writer->addRow(Row::fromValues(['Waktu', 'Produk', 'Varian', 'Tipe', 'Perubahan', 'Fisik Sebelum', 'Fisik Sesudah', 'Catatan', 'Oleh']));
        foreach ($stockHistories as $history) {
            $writer->addRow(Row::fromValues([
                $history->created_at?->format('Y-m-d H:i') ?? '',
                $history->variant?->product?->name ?? '',
                $history->variant?->name ?? '',
                $history->type,
                $history->quantity_change,
                $history->physical_before,
                $history->physical_after,
                $history->note ?? '',
                $history->creator?->name ?? '',
            ]));
        }

        $writer->close();

        SecurityAuditLog::record('report_exported', $request, $request->user(), details: [
            'from' => $from,
            'to' => $to,
        ]);

        return response()
            ->download($filePath, "laporan-bombom-bakery-{$from}-{$to}.xlsx")
            ->deleteFileAfterSend(true);
    }

    public function auditLogs(): JsonResponse
    {
        return response()->json([
            'data' => SecurityAuditLog::query()->latest('id')->limit(100)->get(),
        ]);
    }

    /**
     * @return array{0: string, 1: string}
     */
    private function resolvePeriod(Request $request): array
    {
        $data = $request->validate([
            'from' => ['nullable', 'date'],
            'to' => ['nullable', 'date', 'after_or_equal:from'],
        ]);

        $from = $data['from'] ?? now()->startOfMonth()->toDateString();
        $to = $data['to'] ?? now()->toDateString();

        return [$from, $to];
    }

    private function buildSummaryData(string $from, string $to): array
    {
        $completedBase = Order::query()
            ->where('status', Order::STATUS_COMPLETED)
            ->whereDate('completed_at', '>=', $from)
            ->whereDate('completed_at', '<=', $to);

        $totalSales = (int) (clone $completedBase)->sum('total_amount');
        $completedOrdersCount = (int) (clone $completedBase)->count();

        $totalExpenses = (int) Expense::query()
            ->whereDate('expense_date', '>=', $from)
            ->whereDate('expense_date', '<=', $to)
            ->sum('amount');

        $salesByChannel = Order::query()
            ->join('sales_channels', 'orders.channel_id', '=', 'sales_channels.id')
            ->where('orders.status', Order::STATUS_COMPLETED)
            ->whereDate('orders.completed_at', '>=', $from)
            ->whereDate('orders.completed_at', '<=', $to)
            ->groupBy('sales_channels.id', 'sales_channels.name')
            ->select([
                'sales_channels.id as channel_id',
                'sales_channels.name as channel_name',
                DB::raw('COUNT(orders.id) as orders_count'),
                DB::raw('SUM(orders.total_amount) as total_sales'),
            ])
            ->orderByDesc('total_sales')
            ->get()
            ->toArray();

        $topVariants = OrderItem::query()
            ->join('orders', 'order_items.order_id', '=', 'orders.id')
            ->where('orders.status', Order::STATUS_COMPLETED)
            ->whereDate('orders.completed_at', '>=', $from)
            ->whereDate('orders.completed_at', '<=', $to)
            ->groupBy('order_items.product_name_snapshot', 'order_items.variant_name_snapshot')
            ->select([
                'order_items.product_name_snapshot as product_name',
                'order_items.variant_name_snapshot as variant_name',
                DB::raw('SUM(order_items.quantity) as total_quantity'),
                DB::raw('SUM(order_items.line_total) as total_sales'),
            ])
            ->orderByDesc('total_quantity')
            ->limit(10)
            ->get()
            ->toArray();

        return [
            'period' => ['from' => $from, 'to' => $to],
            'total_sales' => $totalSales,
            'total_expenses' => $totalExpenses,
            'completed_orders_count' => $completedOrdersCount,
            'sales_by_channel' => $salesByChannel,
            'top_variants' => $topVariants,
        ];
    }
}
