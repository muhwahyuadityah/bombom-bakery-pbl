<?php

use App\Http\Controllers\Api\AuthController;
use App\Http\Controllers\Api\DashboardController;
use App\Http\Controllers\Api\ExpenseController;
use App\Http\Controllers\Api\InventoryController;
use App\Http\Controllers\Api\OrderController;
use App\Http\Controllers\Api\ProductController;
use App\Http\Controllers\Api\ReportController;
use App\Http\Controllers\Api\UserController;
use Illuminate\Support\Facades\Route;

Route::post('/login', [AuthController::class, 'login'])->middleware('throttle:login');
Route::post('/auth/firebase-login', [AuthController::class, 'firebaseLogin'])->middleware('throttle:login');

Route::middleware(['auth:sanctum', 'throttle:api', 'role:admin,superadmin'])->group(function () {
    Route::get('/me', [AuthController::class, 'me']);
    Route::post('/logout', [AuthController::class, 'logout']);
    Route::get('/dashboard', [DashboardController::class, 'index']);

    Route::get('/channels', [ProductController::class, 'channels']);

    Route::get('/products', [ProductController::class, 'index']);
    Route::post('/products', [ProductController::class, 'storeProduct']);
    Route::patch('/products/{product}', [ProductController::class, 'updateProduct']);
    Route::delete('/products/{product}', [ProductController::class, 'destroyProduct']);
    Route::post('/products/{product}/image', [ProductController::class, 'uploadProductImage']);
    Route::post('/products/{product}/variants', [ProductController::class, 'storeVariant']);
    Route::patch('/variants/{variant}', [ProductController::class, 'updateVariant']);
    Route::delete('/variants/{variant}', [ProductController::class, 'destroyVariant']);
    Route::post('/variants/{variant}/image', [ProductController::class, 'uploadVariantImage']);
    Route::put('/variants/{variant}/prices', [ProductController::class, 'updateChannelPrices']);

    Route::get('/inventory', [InventoryController::class, 'index']);
    Route::get('/stock-histories', [InventoryController::class, 'histories']);
    Route::post('/inventory/{variant}/production', [InventoryController::class, 'recordProduction']);
    Route::post('/inventory/{variant}/adjust', [InventoryController::class, 'adjust']);

    Route::get('/orders', [OrderController::class, 'index']);
    Route::post('/orders', [OrderController::class, 'store']);
    Route::get('/orders/{order}', [OrderController::class, 'show']);
    Route::post('/orders/{order}/confirm', [OrderController::class, 'confirm']);
    Route::post('/orders/{order}/complete', [OrderController::class, 'complete']);
    Route::post('/orders/{order}/cancel', [OrderController::class, 'cancel']);

    Route::get('/expenses', [ExpenseController::class, 'index']);
    Route::post('/expenses', [ExpenseController::class, 'store']);

    Route::middleware('role:superadmin')->group(function () {
        Route::post('/channels', [ProductController::class, 'storeChannel']);
        Route::patch('/channels/{channel}', [ProductController::class, 'updateChannel']);

        Route::get('/reports/summary', [ReportController::class, 'summary']);
        Route::get('/reports/export', [ReportController::class, 'export']);
        Route::get('/audit-logs', [ReportController::class, 'auditLogs']);

        Route::get('/users', [UserController::class, 'index']);
        Route::post('/users', [UserController::class, 'store']);
        Route::patch('/users/{user}', [UserController::class, 'update']);
    });
});
