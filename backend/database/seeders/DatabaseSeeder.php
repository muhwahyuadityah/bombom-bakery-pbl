<?php

namespace Database\Seeders;

use App\Models\ChannelPrice;
use App\Models\Product;
use App\Models\ProductVariant;
use App\Models\SalesChannel;
use App\Models\User;
use App\Services\FirebaseAuthService;
use Illuminate\Database\Seeder;
use Throwable;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        $seedUsers = [
            [
                'email' => 'owner@bombombakery.id',
                'name' => 'Pemilik Bombom Bakery',
                'password' => 'OwnerDev123!',
                'role' => User::ROLE_SUPERADMIN,
            ],
            [
                'email' => 'admin@bombombakery.id',
                'name' => 'Staf Admin Outlet',
                'password' => 'AdminDev123!',
                'role' => User::ROLE_ADMIN,
            ],
        ];

        $firebase = app(FirebaseAuthService::class);
        foreach ($seedUsers as $seed) {
            $firebaseUid = null;
            if (! app()->runningUnitTests() && $firebase->isConfigured()) {
                try {
                    $firebaseUid = $firebase->provisionUser($seed['email'], $seed['password'], $seed['name']);
                } catch (Throwable $e) {
                    $this->command?->warn("Firebase sync skipped for {$seed['email']}: {$e->getMessage()}");
                }
            }

            $user = User::updateOrCreate(
                ['email' => $seed['email']],
                [
                    'name' => $seed['name'],
                    'password' => $seed['password'],
                    'role' => $seed['role'],
                    'is_active' => true,
                ],
            );

            if ($firebaseUid && $user->firebase_uid !== $firebaseUid) {
                $user->forceFill(['firebase_uid' => $firebaseUid])->save();
            }
        }

        $channels = [
            ['code' => 'outlet', 'name' => 'Outlet Kasir'],
            ['code' => 'whatsapp', 'name' => 'WhatsApp'],
            ['code' => 'gofood', 'name' => 'GoFood'],
            ['code' => 'grabfood', 'name' => 'GrabFood'],
            ['code' => 'shopeefood', 'name' => 'ShopeeFood'],
            ['code' => 'other', 'name' => 'Lainnya'],
        ];

        $channelIds = [];
        foreach ($channels as $ch) {
            $channel = SalesChannel::updateOrCreate(
                ['code' => $ch['code']],
                ['name' => $ch['name'], 'is_active' => true],
            );
            $channelIds[$ch['code']] = $channel->id;
        }

        $productImage = $this->syncSeedImage('products/roti-bombom.jpg');
        $rotiBombom = Product::updateOrCreate(
            ['name' => 'Roti Bombom', 'category' => 'Roti Manis'],
            [
                'is_active' => true,
                'image_path' => $productImage,
            ],
        );

        // Remove old placeholder demo SKUs if unused; deactivate if referenced by historical logs
        ProductVariant::query()
            ->whereIn('sku', ['BBM-CHOCO', 'BBM-CHEESE', 'BBM-MATCHA'])
            ->doesntHave('stockHistories')
            ->delete();
        ProductVariant::query()
            ->whereIn('sku', ['BBM-CHOCO', 'BBM-CHEESE', 'BBM-MATCHA'])
            ->update(['is_active' => false]);

        $ojolChannelCodes = ['gofood', 'grabfood', 'shopeefood'];
        $variants = [
            ['sku' => 'BBM-WHT-ALM', 'name' => 'White Almond', 'image' => 'products/variants/white-almond.jpg', 'physical_stock' => 15, 'minimum_stock' => 5, 'outlet_price' => 18000],
            ['sku' => 'BBM-RED-VLV', 'name' => 'Red Velvet', 'image' => 'products/variants/red-velvet.jpg', 'physical_stock' => 15, 'minimum_stock' => 5, 'outlet_price' => 16000],
            ['sku' => 'BBM-CHO-CRN', 'name' => 'Choco Crunchy', 'image' => 'products/variants/choco-crunchy.jpg', 'physical_stock' => 18, 'minimum_stock' => 5, 'outlet_price' => 16000],
            ['sku' => 'BBM-TIR-ORE', 'name' => 'Tiramisu Oreo', 'image' => 'products/variants/tiramisu-oreo.jpg', 'physical_stock' => 15, 'minimum_stock' => 5, 'outlet_price' => 18000],
            ['sku' => 'BBM-WHT-MTC', 'name' => 'White Matcha', 'image' => 'products/variants/white-matcha.jpg', 'physical_stock' => 12, 'minimum_stock' => 5, 'outlet_price' => 18000],
            ['sku' => 'BBM-CKL-KCG', 'name' => 'Coklat Kacang', 'image' => 'products/variants/coklat-kacang.jpg', 'physical_stock' => 15, 'minimum_stock' => 5, 'outlet_price' => 18000],
            ['sku' => 'BBM-CKL-KJU', 'name' => 'Coklat Keju', 'image' => 'products/variants/coklat-keju.jpg', 'physical_stock' => 18, 'minimum_stock' => 5, 'outlet_price' => 18000],
            ['sku' => 'BBM-CKL-ORI', 'name' => 'Coklat', 'image' => 'products/variants/coklat.jpg', 'physical_stock' => 20, 'minimum_stock' => 5, 'outlet_price' => 16000],
            ['sku' => 'BBM-TIR-ORI', 'name' => 'Tiramisu', 'image' => 'products/variants/tiramisu.jpg', 'physical_stock' => 14, 'minimum_stock' => 5, 'outlet_price' => 16000],
            ['sku' => 'BBM-SSU-KJU', 'name' => 'Susu Keju', 'image' => 'products/variants/susu-keju.jpg', 'physical_stock' => 16, 'minimum_stock' => 5, 'outlet_price' => 18000],
        ];

        foreach ($variants as $v) {
            $imagePath = $this->syncSeedImage($v['image']);
            $variant = $rotiBombom->variants()->updateOrCreate(
                ['sku' => $v['sku']],
                [
                    'name' => $v['name'],
                    'image_path' => $imagePath,
                    'physical_stock' => $v['physical_stock'],
                    'reserved_stock' => 0,
                    'minimum_stock' => $v['minimum_stock'],
                    'is_active' => true,
                ],
            );

            foreach ($channelIds as $code => $channelId) {
                $channelPrice = in_array($code, $ojolChannelCodes, true)
                    ? $v['outlet_price'] + 5000
                    : $v['outlet_price'];
                ChannelPrice::updateOrCreate(
                    ['variant_id' => $variant->id, 'channel_id' => $channelId],
                    ['price' => $channelPrice],
                );
            }
        }
    }

    private function syncSeedImage(string $relativePath): ?string
    {
        $target = storage_path("app/public/{$relativePath}");
        if (! is_file($target) && ! app()->runningUnitTests()) {
            $source = database_path("seeders/assets/{$relativePath}");
            if (is_file($source)) {
                $dir = dirname($target);
                if (! is_dir($dir)) {
                    mkdir($dir, 0755, true);
                }
                copy($source, $target);
            }
        }

        return is_file($target) ? $relativePath : null;
    }
}
