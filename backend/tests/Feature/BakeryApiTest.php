<?php

namespace Tests\Feature;

use App\Models\ChannelPrice;
use App\Models\Product;
use App\Models\SalesChannel;
use App\Models\SecurityAuditLog;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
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
}
