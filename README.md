# Kasir Sederhana

Aplikasi kasir desktop sederhana menggunakan JavaFX dan PostgreSQL. Pilar OOP yang diterapkan adalah **enkapsulasi**: data produk dan item keranjang disimpan pada field `private` dan diakses melalui method.

## Menyiapkan PostgreSQL

Buat database kosong bernama `kasir_db`:

```sql
CREATE DATABASE kasir_db;
```

Aplikasi membuat tabel `produk`, `transaksi`, dan `detail_transaksi` secara otomatis saat dijalankan. Enam produk contoh akan dimasukkan jika belum tersedia.

## Struktur program

- `MainApp` menjalankan aplikasi JavaFX.
- `MainController` mengatur tampilan, keranjang, dan pembayaran.
- `Produk` dan `ItemKeranjang` menyimpan data produk serta item belanja.
- `KasirDatabase` mengelola tabel dan transaksi, sedangkan `KoneksiDatabase` membuka koneksi PostgreSQL.

## Konfigurasi dan menjalankan aplikasi

Atur kredensial PostgreSQL pada konstanta `DB_URL`, `DB_USER`, dan `DB_PASSWORD` di `src/main/java/com/example/tugasakhirpbo/database/KoneksiDatabase.java`. Nilai awal URL adalah `jdbc:postgresql://localhost:5432/kasir_db` dan nama pengguna adalah `postgres`. Ganti `DB_PASSWORD` dengan password PostgreSQL Anda sebelum menjalankan aplikasi. Jangan unggah password asli ke repositori publik.

Jalankan aplikasi dari folder root proyek:

```powershell
.\mvnw.cmd javafx:run
```

Pilih produk untuk memasukkannya ke keranjang, masukkan nominal pembayaran sebagai angka (misalnya `50000`), lalu tekan **Proses Pembayaran**. Penjualan dan detail barang disimpan dalam satu transaksi database.
