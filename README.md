# Kasir Sederhana

Aplikasi kasir desktop sederhana menggunakan JavaFX dan PostgreSQL. Pilar OOP yang diterapkan adalah **enkapsulasi**: data produk dan item keranjang disimpan pada field `private` dan diakses melalui method.

## Menyiapkan PostgreSQL

Buat database kosong bernama `kasir_db`:

```sql
CREATE DATABASE kasir_db;
```

Aplikasi membuat tabel `produk`, `transaksi`, dan `detail_transaksi` secara otomatis saat dijalankan. Enam produk contoh akan dimasukkan jika belum tersedia.

## Menjalankan aplikasi

Isi file `.env` di folder root proyek:

```dotenv
DB_URL=jdbc:postgresql://localhost:5432/kasir_db
DB_USER=postgres
DB_PASSWORD=password-postgresql-anda
```

Ganti `DB_USER` dan `DB_PASSWORD` dengan kredensial PostgreSQL Anda. File `.env` dibaca menggunakan library `dotenv-java` dan diabaikan Git agar password tidak ikut terunggah. Jalankan aplikasi dari folder root proyek:

```powershell
.\mvnw.cmd javafx:run
```

`DB_URL` boleh dihilangkan jika memakai URL bawaan di atas. Environment variables sistem yang bernama sama akan mengesampingkan nilai di `.env`.

Pilih produk untuk memasukkannya ke keranjang, masukkan nominal pembayaran sebagai angka (misalnya `50000`), lalu tekan **Proses Pembayaran**. Penjualan dan detail barang disimpan dalam satu transaksi database.
