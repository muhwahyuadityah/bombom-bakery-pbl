<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Expense;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class ExpenseController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $query = Expense::query()->with('creator:id,name')->latest('expense_date')->latest('id');

        if ($request->filled('from')) {
            $query->whereDate('expense_date', '>=', $request->string('from'));
        }
        if ($request->filled('to')) {
            $query->whereDate('expense_date', '<=', $request->string('to'));
        }

        return response()->json(['data' => $query->limit(100)->get()]);
    }

    public function store(Request $request): JsonResponse
    {
        $data = $request->validate([
            'category' => ['required', 'string', 'max:80'],
            'description' => ['required', 'string', 'max:255'],
            'amount' => ['required', 'integer', 'min:1', 'max:1000000000'],
            'expense_date' => ['required', 'date'],
        ]);

        $expense = Expense::create([
            ...$data,
            'created_by' => $request->user()->id,
        ]);

        return response()->json(['data' => $expense->load('creator:id,name')], 201);
    }
}
