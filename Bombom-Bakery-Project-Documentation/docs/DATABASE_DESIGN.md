# Database Design — Initial Proposal

Rancangan ini konseptual dan harus divalidasi oleh agent sebelum implementasi. Firebase Realtime Database adalah database dokumen berbasis pohon JSON, bukan database relasional.

## 1. Node utama

```text
users/{uid}
products/{productId}
categories/{categoryId}
variants/{variantId}
channel_prices/{variantId}/{channelId}
orders/{orderId}
inventory/{variantId}
stock_history/{historyId}
expenses/{expenseId}
settings/sales_channels/{channelId}
settings/expense_categories/{categoryId}
```

## 2. Contoh users

```json
{
  "uid": {
    "name": "Nama Pengguna",
    "email": "user@example.com",
    "role": "admin",
    "active": true,
    "createdAt": 0
  }
}
```

Role hanya `superadmin` atau `admin`.

## 3. Contoh products dan variants

```json
{
  "products": {
    "product_001": {
      "name": "Roti Bombom",
      "categoryId": "bread",
      "active": true
    }
  },
  "variants": {
    "variant_001": {
      "productId": "product_001",
      "name": "Chocolate",
      "active": true,
      "minimumStock": 5
    }
  }
}
```

## 4. Contoh channel prices

```json
{
  "channel_prices": {
    "variant_001": {
      "outlet": 15000,
      "whatsapp": 15000,
      "gofood": 18000,
      "grabfood": 18000,
      "shopeefood": 18000
    }
  }
}
```

Nilai di atas hanya contoh struktur, bukan harga aktual Bombom Bakery.

## 5. Contoh inventory

```json
{
  "inventory": {
    "variant_001": {
      "physicalStock": 20,
      "reservedStock": 8,
      "minimumStock": 5,
      "updatedAt": 0
    }
  }
}
```

Available stock dihitung sebagai physicalStock - reservedStock. Jika diperlukan untuk performa, nilai tersedia dapat disimpan sebagai denormalisasi tetapi harus dijaga konsistensinya.

## 6. Contoh order

```json
{
  "orders": {
    "order_001": {
      "orderNumber": "BB-2026-0001",
      "channelId": "outlet",
      "status": "confirmed",
      "items": {
        "item_001": {
          "variantId": "variant_001",
          "productNameSnapshot": "Roti Bombom",
          "variantNameSnapshot": "Chocolate",
          "quantity": 2,
          "unitPrice": 15000,
          "lineTotal": 30000
        }
      },
      "subtotal": 30000,
      "discount": 0,
      "total": 30000,
      "paymentMethod": "cash",
      "createdBy": "uid",
      "createdAt": 0,
      "updatedAt": 0,
      "stockAllocated": true,
      "stockDeducted": false
    }
  }
}
```

Timestamp `0` dan angka harga hanya placeholder ilustratif.

## 7. Contoh stock history

```json
{
  "stock_history": {
    "history_001": {
      "variantId": "variant_001",
      "type": "production_in",
      "quantity": 15,
      "physicalBefore": 10,
      "physicalAfter": 25,
      "referenceId": "production_entry_001",
      "note": "Hasil produksi",
      "createdBy": "uid",
      "createdAt": 0
    }
  }
}
```

Jenis riwayat dapat meliputi production_in, order_reserved, order_completed_out, reservation_released, dan adjustment.

## 8. Contoh expenses

```json
{
  "expenses": {
    "expense_001": {
      "categoryId": "operational",
      "description": "Contoh pengeluaran",
      "amount": 50000,
      "date": "2026-11-18",
      "createdBy": "uid",
      "createdAt": 0
    }
  }
}
```

## 9. Catatan desain

- Simpan snapshot item pada order.
- Pertimbangkan indeks/query berdasarkan tanggal, status, kanal, dan productId.
- Hindari nested data terlalu dalam.
- Tentukan strategi pagination.
- Definisikan Security Rules sebelum data produksi.
- Rancang operasi stok agar tidak terjadi partial update, stok negatif, atau duplikasi.
- Jangan menyimpan password di node users.
- Finalisasi schema setelah user flow dan business rules disetujui.
