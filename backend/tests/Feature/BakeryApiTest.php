<?php

namespace Tests\Feature;

use App\Models\ChannelPrice;
use App\Models\Product;
use App\Models\SalesChannel;
use App\Models\SecurityAuditLog;
use App\Models\User;
use App\Services\FirebaseAuthService;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Http\UploadedFile;
use Illuminate\Support\Facades\Storage;
use Mockery;
use OpenSpout\Reader\XLSX\Reader;
use RuntimeException;
use Tests\TestCase;

class BakeryApiTest extends TestCase
{
    use RefreshDatabase;

    private User $superadmin;
    private User $admin;
    private SalesChannel $outlet;
    private SalesChannel $gofood;
    private \App\Models\ProductVariant $variant;

    protected function setUp(): void
    {
        parent::setUp();

        $this->superadmin = User::factory()->create([
            'email' => 'owner@bombombakery.id',
            'password' => 'OwnerPass123!',
            'role' => User::ROLE_SUPERADMIN,
            'is_active' => true,
        ]);

        $this->admin = User::factory()->create([
            'email' => 'admin@bombombakery.id',
            'password' => 'AdminPass123!',
            'role' => User::ROLE_ADMIN,
            'is_active' => true,
        ]);

        $this->outlet = SalesChannel::create(['code' => 'outlet', 'name' => 'Outlet Kasir', 'is_active' => true]);
        $this->gofood = SalesChannel::create(['code' => 'gofood', 'name' => 'GoFood', 'is_active' => true]);

        $product = Product::create(['name' => 'Roti Bombom', 'category' => 'Roti Manis', 'is_active' => true]);
        $this->variant = $product->variants()->create([
            'sku' => 'BBM-01',
            'name' => 'Chocolate',
            'physical_stock' => 20,
            'reserved_stock' => 0,
            'minimum_stock' => 5,
            'is_active' => true,
        ]);

        ChannelPrice::create(['variant_id' => $this->variant->id, 'channel_id' => $this->outlet->id, 'price' => 15000]);
        ChannelPrice::create(['variant_id' => $this->variant->id, 'channel_id' => $this->gofood->id, 'price' => 18000]);
    }

    public function test_login_logout_and_failed_login_audit_log(): void
    {
        $this->postJson('/api/login', [
            'email' => 'admin@bombombakery.id',
            'password' => 'WrongPassword',
        ])->assertStatus(401);

        $this->assertDatabaseHas('security_audit_logs', [
            'email' => 'admin@bombombakery.id',
            'event' => 'login_failed',
        ]);

        $login = $this->postJson('/api/login', [
            'email' => 'admin@bombombakery.id',
            'password' => 'AdminPass123!',
        ])->assertOk();

        $token = $login->json('token');
        $this->assertNotEmpty($token);

        $this->withToken($token)->getJson('/api/me')->assertOk()->assertJsonPath('user.role', 'admin');
        $this->withToken($token)->postJson('/api/logout')->assertOk();

        $this->assertDatabaseHas('security_audit_logs', ['event' => 'logout']);
    }

    public function test_rbac_admin_can_edit_prices_and_add_expense_but_cannot_access_reports_or_users(): void
    {
        $adminToken = $this->admin->createToken('test')->plainTextToken;

        $this->withToken($adminToken)->putJson("/api/variants/{$this->variant->id}/prices", [
            'prices' => [
                ['channel_id' => $this->outlet->id, 'price' => 16000],
            ],
        ])->assertOk();

        $this->withToken($adminToken)->postJson('/api/expenses', [
            'category' => 'Kemasan',
            'description' => 'Paperbag 100 pcs',
            'amount' => 50000,
            'expense_date' => now()->toDateString(),
        ])->assertCreated();

        $this->withToken($adminToken)->getJson('/api/reports/summary')->assertStatus(403);
        $this->withToken($adminToken)->getJson('/api/reports/export')->assertStatus(403);
        $this->withToken($adminToken)->getJson('/api/users')->assertStatus(403);

        $this->assertSame(3, SecurityAuditLog::where('event', 'access_denied')->count());
    }

    public function test_stock_allocation_completion_idempotency_cancellation_and_insufficient_stock(): void
    {
        $adminToken = $this->admin->createToken('test')->plainTextToken;

        $create = $this->withToken($adminToken)->postJson('/api/orders', [
            'channel_id' => $this->gofood->id,
            'customer_name' => 'Ratna',
            'payment_method' => 'platform',
            'items' => [
                ['variant_id' => $this->variant->id, 'quantity' => 8],
            ],
        ])->assertCreated();

        $orderId = $create->json('data.id');
        $this->assertSame(144000, $create->json('data.total_amount'));

        // Before confirm: physical=20, reserved=0, available=20
        $this->variant->refresh();
        $this->assertSame(20, $this->variant->physical_stock);
        $this->assertSame(0, $this->variant->reserved_stock);

        // Confirm allocates stock without reducing physical stock
        $this->withToken($adminToken)->postJson("/api/orders/{$orderId}/confirm")->assertOk();
        $this->variant->refresh();
        $this->assertSame(20, $this->variant->physical_stock);
        $this->assertSame(8, $this->variant->reserved_stock);
        $this->assertSame(12, $this->variant->available_stock);

        // Order exceeding remaining available (12) cannot be confirmed
        $tooLarge = $this->withToken($adminToken)->postJson('/api/orders', [
            'channel_id' => $this->outlet->id,
            'payment_method' => 'cash',
            'items' => [
                ['variant_id' => $this->variant->id, 'quantity' => 15],
            ],
        ])->assertCreated();
        $this->withToken($adminToken)->postJson("/api/orders/{$tooLarge->json('data.id')}/confirm")->assertStatus(422);

        // Complete deducts physical stock and releases reservation once
        $this->withToken($adminToken)->postJson("/api/orders/{$orderId}/complete")->assertOk();
        $this->variant->refresh();
        $this->assertSame(12, $this->variant->physical_stock);
        $this->assertSame(0, $this->variant->reserved_stock);
        $this->assertSame(12, $this->variant->available_stock);

        // Double complete rejected idempotently
        $this->withToken($adminToken)->postJson("/api/orders/{$orderId}/complete")->assertStatus(422);
        $this->variant->refresh();
        $this->assertSame(12, $this->variant->physical_stock);

        // Cancel confirmed order releases reservation cleanly
        $toCancel = $this->withToken($adminToken)->postJson('/api/orders', [
            'channel_id' => $this->outlet->id,
            'payment_method' => 'cash',
            'confirm_immediately' => true,
            'items' => [
                ['variant_id' => $this->variant->id, 'quantity' => 5],
            ],
        ])->assertCreated();

        $this->variant->refresh();
        $this->assertSame(7, $this->variant->available_stock);

        $this->withToken($adminToken)->postJson("/api/orders/{$toCancel->json('data.id')}/cancel")->assertOk();
        $this->variant->refresh();
        $this->assertSame(12, $this->variant->physical_stock);
        $this->assertSame(0, $this->variant->reserved_stock);
        $this->assertSame(12, $this->variant->available_stock);
    }

    public function test_superadmin_can_view_report_summary_export_xlsx_and_manage_users(): void
    {
        $ownerToken = $this->superadmin->createToken('test')->plainTextToken;

        $this->withToken($ownerToken)->postJson('/api/orders', [
            'channel_id' => $this->outlet->id,
            'payment_method' => 'qris',
            'confirm_immediately' => true,
            'items' => [
                ['variant_id' => $this->variant->id, 'quantity' => 2],
            ],
        ])->assertCreated();

        $orderId = \App\Models\Order::latest('id')->first()->id;
        $this->withToken($ownerToken)->postJson("/api/orders/{$orderId}/complete")->assertOk();

        $this->withToken($ownerToken)->getJson('/api/reports/summary')
            ->assertOk()
            ->assertJsonPath('total_sales', 30000)
            ->assertJsonPath('completed_orders_count', 1);

        $export = $this->withToken($ownerToken)->get('/api/reports/export');
        $export->assertOk();
        $this->assertStringContainsString(
            'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
            (string) $export->headers->get('Content-Type'),
        );

        $newUser = $this->withToken($ownerToken)->postJson('/api/users', [
            'name' => 'Admin Kasir 2',
            'email' => 'kasir2@bombombakery.id',
            'password' => 'KasirAman123!',
        ])->assertCreated();

        $this->withToken($ownerToken)->patchJson("/api/users/{$newUser->json('data.id')}", [
            'is_active' => false,
        ])->assertOk()->assertJsonPath('data.is_active', false);

        // Cannot self-escalate or deactivate self
        $this->withToken($ownerToken)->patchJson("/api/users/{$this->superadmin->id}", [
            'is_active' => false,
        ])->assertStatus(422);
    }

    public function test_superadmin_export_xlsx_returns_valid_workbook_with_expected_sheets(): void
    {
        $ownerToken = $this->superadmin->createToken('test')->plainTextToken;
        $today = now()->toDateString();

        $create = $this->withToken($ownerToken)->postJson('/api/orders', [
            'channel_id' => $this->outlet->id,
            'customer_name' => 'Budi',
            'payment_method' => 'qris',
            'confirm_immediately' => true,
            'items' => [
                ['variant_id' => $this->variant->id, 'quantity' => 3],
            ],
        ])->assertCreated();

        $orderId = $create->json('data.id');
        $this->withToken($ownerToken)->postJson("/api/orders/{$orderId}/complete")->assertOk();

        $this->withToken($ownerToken)->postJson('/api/expenses', [
            'category' => 'Bahan Baku',
            'description' => 'Mentega Wisman',
            'amount' => 120000,
            'expense_date' => $today,
        ])->assertCreated();

        $response = $this->withToken($ownerToken)->get("/api/reports/export?from={$today}&to={$today}");
        $response->assertOk();
        $this->assertStringContainsString(
            'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
            (string) $response->headers->get('Content-Type'),
        );
        $this->assertStringContainsString('.xlsx', (string) $response->headers->get('Content-Disposition'));

        $binary = $response->streamedContent();
        $this->assertStringStartsWith('PK', $binary);

        $tmpPath = sys_get_temp_dir().'/bombom-test-export-'.uniqid('', true).'.xlsx';
        file_put_contents($tmpPath, $binary);

        try {
            $reader = new Reader();
            $reader->open($tmpPath);

            $sheetNames = [];
            $ringkasanText = [];
            foreach ($reader->getSheetIterator() as $sheet) {
                $sheetNames[] = $sheet->getName();
                if ($sheet->getName() === 'Ringkasan') {
                    foreach ($sheet->getRowIterator() as $row) {
                        $ringkasanText[] = implode('|', $row->toArray());
                    }
                }
            }
            $reader->close();

            $this->assertSame(['Ringkasan', 'Pesanan Selesai', 'Pengeluaran', 'Riwayat Stok'], $sheetNames);
            $joined = implode("\n", $ringkasanText);
            $this->assertStringContainsString('45000', $joined);
            $this->assertStringContainsString('120000', $joined);
        } finally {
            @unlink($tmpPath);
        }
    }

    public function test_firebase_login_bridge_and_user_sync_enforce_rbac_and_audit_logs(): void
    {
        $mockFirebase = Mockery::mock(FirebaseAuthService::class);
        $this->app->instance(FirebaseAuthService::class, $mockFirebase);

        // 1. Invalid token returns 401 and records firebase_login_failed
        $mockFirebase->shouldReceive('verifyIdToken')
            ->once()
            ->with('bad-token')
            ->andThrow(new RuntimeException('Invalid ID token'));

        $this->postJson('/api/auth/firebase-login', ['id_token' => 'bad-token'])
            ->assertStatus(401);

        $this->assertDatabaseHas('security_audit_logs', ['event' => 'firebase_login_failed']);

        // 2. Unregistered email in MySQL returns 403 and records firebase_login_unregistered
        $mockFirebase->shouldReceive('verifyIdToken')
            ->once()
            ->with('unknown-user-token')
            ->andReturn([
                'uid' => 'fb-uid-unknown',
                'email' => 'outsider@gmail.com',
                'name' => 'Outsider',
                'email_verified' => true,
            ]);

        $this->postJson('/api/auth/firebase-login', ['id_token' => 'unknown-user-token'])
            ->assertStatus(403);

        $this->assertDatabaseHas('security_audit_logs', [
            'event' => 'firebase_login_unregistered',
            'email' => 'outsider@gmail.com',
        ]);

        // 3. Valid token links firebase_uid, returns Sanctum token, and logs firebase_login_success
        $mockFirebase->shouldReceive('verifyIdToken')
            ->once()
            ->with('valid-owner-token')
            ->andReturn([
                'uid' => 'fb-uid-owner-123',
                'email' => 'owner@bombombakery.id',
                'name' => 'Pemilik',
                'email_verified' => true,
            ]);

        $login = $this->postJson('/api/auth/firebase-login', [
            'id_token' => 'valid-owner-token',
            'device_name' => 'pixel-test',
        ])->assertOk();

        $login->assertJsonPath('user.role', 'superadmin')
            ->assertJsonPath('user.firebase_uid', 'fb-uid-owner-123');

        $ownerToken = $login->json('token');
        $this->assertDatabaseHas('users', [
            'id' => $this->superadmin->id,
            'firebase_uid' => 'fb-uid-owner-123',
        ]);
        $this->assertDatabaseHas('security_audit_logs', [
            'event' => 'firebase_login_success',
            'user_id' => $this->superadmin->id,
        ]);

        // 4. Superadmin creating & disabling Admin syncs to FirebaseAuthService
        $mockFirebase->shouldReceive('provisionUser')
            ->once()
            ->with('kasir3@bombombakery.id', 'KasirAman123!', 'Admin Kasir 3')
            ->andReturn('fb-uid-kasir-3');

        $created = $this->withToken($ownerToken)->postJson('/api/users', [
            'name' => 'Admin Kasir 3',
            'email' => 'kasir3@bombombakery.id',
            'password' => 'KasirAman123!',
        ])->assertCreated();

        $created->assertJsonPath('data.firebase_uid', 'fb-uid-kasir-3');

        $mockFirebase->shouldReceive('syncUser')
            ->once()
            ->with('kasir3@bombombakery.id', 'fb-uid-kasir-3', ['is_active' => false])
            ->andReturn('fb-uid-kasir-3');

        $this->withToken($ownerToken)->patchJson("/api/users/{$created->json('data.id')}", [
            'is_active' => false,
        ])->assertOk()->assertJsonPath('data.is_active', false);

        // 5. Inactive user blocked even with valid Firebase token
        $mockFirebase->shouldReceive('verifyIdToken')
            ->once()
            ->with('inactive-kasir-token')
            ->andReturn([
                'uid' => 'fb-uid-kasir-3',
                'email' => 'kasir3@bombombakery.id',
                'name' => 'Admin Kasir 3',
                'email_verified' => true,
            ]);

        $this->postJson('/api/auth/firebase-login', ['id_token' => 'inactive-kasir-token'])
            ->assertStatus(403);

        $this->assertDatabaseHas('security_audit_logs', [
            'event' => 'login_blocked_inactive',
            'email' => 'kasir3@bombombakery.id',
        ]);
    }

    public function test_admin_can_upload_product_and_variant_images(): void
    {
        Storage::fake('public');
        $adminToken = $this->admin->createToken('test')->plainTextToken;
        $product = $this->variant->product;

        $uploadProduct = $this->withToken($adminToken)->post("/api/products/{$product->id}/image", [
            'image' => UploadedFile::fake()->image('roti-bombom.jpg', 400, 400),
        ])->assertOk();

        $productPath = $uploadProduct->json('data.image_path');
        $this->assertNotEmpty($productPath);
        $this->assertStringStartsWith('/storage/', (string) $uploadProduct->json('data.image_url'));
        Storage::disk('public')->assertExists($productPath);

        $uploadVariant = $this->withToken($adminToken)->post("/api/variants/{$this->variant->id}/image", [
            'image' => UploadedFile::fake()->image('choco-lava.png', 400, 400),
        ])->assertOk();

        $variantPath = $uploadVariant->json('data.image_path');
        $this->assertNotEmpty($variantPath);
        Storage::disk('public')->assertExists($variantPath);
    }

    public function test_admin_can_soft_delete_product_and_variant_preserving_orders(): void
    {
        $adminToken = $this->admin->createToken('test')->plainTextToken;
        $product = $this->variant->product;

        $extraVariant = $product->variants()->create([
            'sku' => 'BBM-EXTRA',
            'name' => 'Keju Lumer',
            'physical_stock' => 10,
            'reserved_stock' => 0,
            'minimum_stock' => 2,
            'is_active' => true,
        ]);

        // Place order on primary variant so sales ranking & order retention are verified
        $this->withToken($adminToken)->postJson('/api/orders', [
            'channel_id' => $this->outlet->id,
            'payment_method' => 'cash',
            'confirm_immediately' => true,
            'items' => [
                ['variant_id' => $this->variant->id, 'quantity' => 4],
            ],
        ])->assertCreated();

        $catalog = $this->withToken($adminToken)->getJson('/api/products?active_only=1')->assertOk();
        $this->assertSame(4, (int) $catalog->json('data.0.variants.0.sold_last_30d'));

        // Delete variant -> hidden from catalog, existing order remains intact
        $this->withToken($adminToken)->deleteJson("/api/variants/{$extraVariant->id}")->assertOk();
        $this->assertSoftDeleted('product_variants', ['id' => $extraVariant->id]);

        // Delete product -> soft-deletes product and remaining variants
        $this->withToken($adminToken)->deleteJson("/api/products/{$product->id}")->assertOk();
        $this->assertSoftDeleted('products', ['id' => $product->id]);
        $this->assertSoftDeleted('product_variants', ['id' => $this->variant->id]);
        $this->assertEmpty($this->withToken($adminToken)->getJson('/api/products?active_only=1')->json('data'));
        $this->assertCount(1, $this->withToken($adminToken)->getJson('/api/orders')->json('data'));
    }

    public function test_security_hardening_audit_logs_soft_deleted_order_rejection_and_password_login_switch(): void
    {
        $this->assertSame(1440, config('sanctum.expiration'));

        $ownerToken = $this->superadmin->createToken('test')->plainTextToken;
        $adminToken = $this->admin->createToken('test')->plainTextToken;

        // Sensitive actions record security audit events
        $this->withToken($adminToken)->putJson("/api/variants/{$this->variant->id}/prices", [
            'prices' => [['channel_id' => $this->outlet->id, 'price' => 17000]],
        ])->assertOk();

        $this->withToken($adminToken)->postJson("/api/inventory/{$this->variant->id}/adjust", [
            'physical_stock' => 18,
            'note' => 'Koreksi stok sore',
        ])->assertOk();

        $createdOrder = $this->withToken($adminToken)->postJson('/api/orders', [
            'channel_id' => $this->outlet->id,
            'payment_method' => 'cash',
            'items' => [['variant_id' => $this->variant->id, 'quantity' => 1]],
        ])->assertCreated();
        $this->withToken($adminToken)->postJson("/api/orders/{$createdOrder->json('data.id')}/cancel")->assertOk();

        // Soft-deleted variant cannot be ordered
        $this->withToken($adminToken)->deleteJson("/api/variants/{$this->variant->id}")->assertOk();
        $this->withToken($adminToken)->postJson('/api/orders', [
            'channel_id' => $this->outlet->id,
            'payment_method' => 'cash',
            'items' => [['variant_id' => $this->variant->id, 'quantity' => 1]],
        ])->assertStatus(422);

        // Audit logs endpoint rejects admin with 403
        $this->withToken($adminToken)->getJson('/api/audit-logs')->assertStatus(403);

        // Switch authenticated guard to superadmin for export & audit log read
        $this->app['auth']->forgetGuards();
        $this->withToken($ownerToken)->get('/api/reports/export')->assertOk();

        foreach (['price_updated', 'stock_adjusted', 'order_cancelled', 'report_exported', 'variant_deleted'] as $event) {
            $this->assertDatabaseHas('security_audit_logs', ['event' => $event]);
        }

        $this->withToken($ownerToken)->getJson('/api/audit-logs')
            ->assertOk()
            ->assertJsonStructure(['data' => [['id', 'event', 'email', 'ip_address', 'path', 'created_at']]]);

        // Password login fallback can be disabled via config/env for Firebase-only production
        config(['auth.password_login_enabled' => false]);
        $this->postJson('/api/login', [
            'email' => 'admin@bombombakery.id',
            'password' => 'AdminPass123!',
        ])->assertStatus(403);
        $this->assertDatabaseHas('security_audit_logs', ['event' => 'password_login_disabled']);
    }
}
