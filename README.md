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
- `MainController` mengoordinasikan alur kasir, pembayaran, pembatalan, dan pembukaan riwayat.
- `KatalogProdukView` mengatur pencarian dan tampilan kartu produk.
- `KeranjangTableView` mengatur tabel, total, dan sorotan item pada keranjang.
- `KeranjangBelanja` mengelola item, perubahan jumlah, serta perhitungan total keranjang.
- `RiwayatController` mengatur jendela riwayat transaksi.
- `Produk` dan `ItemKeranjang` menyimpan data produk serta item belanja.
- `Transaksi` dan `DetailTransaksi` menyimpan data riwayat penjualan yang dibaca dari database.
- `FormatRupiah` mengubah nominal menjadi format rupiah.
- `KasirDatabase` mengelola tabel dan transaksi, sedangkan `KoneksiDatabase` membuka koneksi PostgreSQL.

## Konfigurasi dan menjalankan aplikasi

Salin `database.properties.example` menjadi `database.properties` di folder root proyek, lalu sesuaikan `db.url`, `db.user`, dan `db.password` dengan konfigurasi PostgreSQL Anda. File `database.properties` diabaikan oleh Git agar password tidak ikut terunggah. Jika konfigurasi disimpan di lokasi lain, jalankan aplikasi dengan properti Java `-Dkasir.config=path/ke/database.properties`.

Jalankan aplikasi dari folder root proyek:

```powershell
.\mvnw.cmd javafx:run
```

Pilih produk untuk memasukkannya ke keranjang, masukkan nominal pembayaran sebagai angka (misalnya `50000`), lalu tekan **Proses Pembayaran**. Penjualan dan detail barang disimpan dalam satu transaksi database.

Untuk mengurangi jumlah barang, klik baris produk di tabel keranjang lalu tekan **Kurangi**. Jumlahnya berkurang satu; jika tinggal satu, produk dihapus dari keranjang.

Tekan **Riwayat Transaksi** di bagian atas untuk membuka jendela riwayat. Jendela ini menampilkan semua transaksi (terbaru di atas), dan memilih satu transaksi menampilkan daftar barang yang dibeli. Riwayat ikut diperbarui setiap kali pembayaran berhasil.
