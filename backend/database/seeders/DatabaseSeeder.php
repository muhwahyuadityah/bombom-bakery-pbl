<?php

namespace Database\Seeders;

use App\Models\ChannelPrice;
use App\Models\Product;
use App\Models\SalesChannel;
use App\Models\User;
use Illuminate\Database\Seeder;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        User::updateOrCreate(
            ['email' => 'owner@bombombakery.id'],
            [
                'name' => 'Pemilik Bombom Bakery',
                'password' => 'OwnerDev123!',
                'role' => User::ROLE_SUPERADMIN,
                'is_active' => true,
            ],
        );

        User::updateOrCreate(
            ['email' => 'admin@bombombakery.id'],
            [
                'name' => 'Staf Admin Outlet',
                'password' => 'AdminDev123!',
                'role' => User::ROLE_ADMIN,
                'is_active' => true,
            ],
        );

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

        $rotiBombom = Product::firstOrCreate(
            ['name' => 'Roti Bombom', 'category' => 'Roti Manis'],
            ['is_active' => true],
        );

        $variants = [
            ['sku' => 'BBM-CHOCO', 'name' => 'Chocolate Lava', 'physical_stock' => 20, 'minimum_stock' => 5, 'base' => 15000, 'ojol' => 18000],
            ['sku' => 'BBM-CHEESE', 'name' => 'Keju Spesial', 'physical_stock' => 15, 'minimum_stock' => 5, 'base' => 15000, 'ojol' => 18000],
            ['sku' => 'BBM-MATCHA', 'name' => 'Matcha Cream', 'physical_stock' => 10, 'minimum_stock' => 5, 'base' => 16000, 'ojol' => 19500],
        ];

        foreach ($variants as $v) {
            $variant = $rotiBombom->variants()->updateOrCreate(
                ['sku' => $v['sku']],
                [
                    'name' => $v['name'],
                    'physical_stock' => $v['physical_stock'],
                    'reserved_stock' => 0,
                    'minimum_stock' => $v['minimum_stock'],
                    'is_active' => true,
                ],
            );

            foreach ($channelIds as $code => $channelId) {
                $price = in_array($code, ['gofood', 'grabfood', 'shopeefood'], true) ? $v['ojol'] : $v['base'];
                ChannelPrice::updateOrCreate(
                    ['variant_id' => $variant->id, 'channel_id' => $channelId],
                    ['price' => $price],
                );
            }
        }
    }
}
