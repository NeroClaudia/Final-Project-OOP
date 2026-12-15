# Kasir Sederhana (Point of Sale)

Aplikasi kasir desktop berbasis **JavaFX** dan **PostgreSQL** untuk proyek akhir Pemrograman Berorientasi Objek (PBO). Aplikasi ini mendukung pengelolaan keranjang belanja, pencarian katalog produk, pemilihan metode pembayaran (Tunai, QRIS, Kartu Debit), serta pencatatan riwayat transaksi.

## Tampilan Aplikasi

### Jendela Kasir Utama
![Tampilan Kasir Utama](docs/screenshot-kasir.png)

### Jendela Riwayat Transaksi
![Tampilan Riwayat Transaksi](docs/screenshot-riwayat.png)

---

## Desain OOP yang Diterapkan

Aplikasi ini menerapkan **Interface**, **Abstract Class**, **Polymorphism**, dan **Encapsulation**:

1. **Interface — `MetodePembayaran`** (`pembayaran/MetodePembayaran.java`)
   Menetapkan kontrak bersama bagi semua jenis pembayaran (`getNama()`, `butuhInputNominal()`, `hitungBiayaAdmin()`, `prosesPembayaran()`, `hitungTotalTagihan()`, `hitungKembalian()`).
   - `PembayaranTunai` mengimplementasikan `MetodePembayaran` secara langsung: membutuhkan input nominal uang tunai, menolak jika uang kurang, dan menghitung kembalian.

2. **Abstract Class — `PembayaranDigital` dan `Produk`**
   - `PembayaranDigital` (`pembayaran/PembayaranDigital.java`) menjadi kerangka dasar semua pembayaran non-tunai. Perilaku bersama—tidak butuh input nominal dan otomatis dibayar pas sesuai tagihan—ditulis sekali di kelas abstrak ini. Subclass konkret **`PembayaranQris`** (admin Rp0) dan **`PembayaranKartuDebit`** (admin Rp1.000) cukup mengisi `getNama()` dan `hitungBiayaAdmin()`.
   - `Produk` (`model/Produk.java`) menjadi kerangka dasar seluruh item katalog dengan atribut terenkapsulasi (`id`, `nama`, `harga`) serta method abstrak `getKategori()` dan `getKeterangan()`. Subclass konkretnya adalah **`Makanan`**, **`Minuman`**, dan **`ProdukLainnya`**, yang dibuat lewat factory `Produk.buat(...)` saat membaca data dari database.

3. **Polymorphism**
   - `MainController` memegang metode pembayaran hanya melalui satu tipe referensi `ComboBox<MetodePembayaran>`. Saat kasir mengganti metode atau menekan **Proses Pembayaran**, pemanggilan `metode.hitungBiayaAdmin(...)`, `metode.butuhInputNominal()`, dan `metode.prosesPembayaran(...)` mengeksekusi perilaku berbeda sesuai objek aslinya (Tunai, QRIS, atau Kartu Debit).
   - `KatalogProdukView` menerima `List<Produk>` dan memanggil `produk.getKategori()` serta `produk.getKeterangan()` secara polimorfik tanpa mengecek jenis subclass-nya satu per satu.

4. **Encapsulation**
   Seluruh field pada model (`Produk`, `ItemKeranjang`, `Transaksi`, `DetailTransaksi`) dan layanan (`KeranjangBelanja`) bersifat `private` dan hanya diakses melalui method publik.

### Diagram Kelas OOP

```mermaid
classDiagram
    class MetodePembayaran {
        <<interface>>
        +getNama() String
        +butuhInputNominal() boolean
        +hitungBiayaAdmin(subtotal) BigDecimal
        +prosesPembayaran(totalTagihan, nominalInput) BigDecimal
        +hitungTotalTagihan(subtotal) BigDecimal
        +hitungKembalian(totalTagihan, jumlahDibayar) BigDecimal
    }

    class PembayaranTunai {
        +getNama() String
        +butuhInputNominal() boolean
        +hitungBiayaAdmin(subtotal) BigDecimal
        +prosesPembayaran(totalTagihan, nominalInput) BigDecimal
    }

    class PembayaranDigital {
        <<abstract>>
        +butuhInputNominal() boolean
        +prosesPembayaran(totalTagihan, nominalInput) BigDecimal
        +getNama()* String
        +hitungBiayaAdmin(subtotal)* BigDecimal
    }

    class PembayaranQris {
        +getNama() String
        +hitungBiayaAdmin(subtotal) BigDecimal
    }

    class PembayaranKartuDebit {
        +BIAYA_ADMIN BigDecimal
        +getNama() String
        +hitungBiayaAdmin(subtotal) BigDecimal
    }

    MetodePembayaran <|.. PembayaranTunai
    MetodePembayaran <|.. PembayaranDigital
    PembayaranDigital <|-- PembayaranQris
    PembayaranDigital <|-- PembayaranKartuDebit

    class Produk {
        <<abstract>>
        -id int
        -nama String
        -harga BigDecimal
        +buat(id, nama, kategori, harga)$ Produk
        +getKategori()* String
        +getKeterangan()* String
    }

    class Makanan {
        +getKategori() String
        +getKeterangan() String
    }

    class Minuman {
        +getKategori() String
        +getKeterangan() String
    }

    class ProdukLainnya {
        -kategori String
        +getKategori() String
        +getKeterangan() String
    }

    Produk <|-- Makanan
    Produk <|-- Minuman
    Produk <|-- ProdukLainnya
```

---

## Alur Program

1. **Inisialisasi**: `MainApp` membuka jendela utama (`hello-view.fxml`). `MainController` menyiapkan tabel PostgreSQL melalui `KasirDatabase.siapkanDatabase()`, memuat daftar produk (`Produk.buat(...)`) ke `KatalogProdukView`, dan mengisi `ComboBox<MetodePembayaran>`.
2. **Pemilihan Barang**: Kasir mencari produk atau menekan **+ Tambah** pada kartu produk. `KeranjangBelanja` menambahkan item atau menaikkan jumlahnya, lalu `KeranjangTableView` memperbarui tabel dan sorotan baris. Tombol **Kurangi** mengurangi jumlah item terpilih (atau menghapusnya jika sisa satu).
3. **Pemilihan Metode & Perhitungan**: Kasir memilih **Tunai**, **QRIS**, atau **Kartu Debit**. Biaya admin, total tagihan, status kolom uang pembayaran, dan kembalian otomatis diperbarui secara polimorfik. Kolom nominal menerima format angka biasa (`50000`), bertitik (`50.000`), maupun berawalan `Rp`.
4. **Proses Pembayaran**: Saat **Proses Pembayaran** ditekan, objek `MetodePembayaran` memvalidasi pembayaran. Jika valid, `KasirDatabase.simpanTransaksi(...)` menyimpan header transaksi dan seluruh detail barang dalam satu transaksi SQL (dengan rollback jika gagal).
5. **Riwayat Transaksi**: Tombol **Riwayat Transaksi** membuka jendela kedua (`riwayat-view.fxml`) yang menampilkan semua transaksi terbaru lengkap dengan metode pembayaran, biaya admin, dan rincian barang saat baris dipilih.

---

## Struktur Program

- `MainApp` — titik masuk aplikasi JavaFX.
- `pembayaran/` — `MetodePembayaran` (interface), `PembayaranTunai`, `PembayaranDigital` (abstract), `PembayaranQris`, `PembayaranKartuDebit`, dan `PembayaranDitolakException`.
- `model/` — `Produk` (abstract), `Makanan`, `Minuman`, `ProdukLainnya`, `ItemKeranjang`, `Transaksi`, dan `DetailTransaksi`.
- `service/` — `KeranjangBelanja` mengelola item, jumlah, dan perhitungan subtotal.
- `controller/` — `MainController`, `KatalogProdukView`, `KeranjangTableView`, dan `RiwayatController`.
- `database/` — `KasirDatabase` (CRUD & migrasi tabel otomatis) dan `KoneksiDatabase` (pembacaan `database.properties`).
- `util/` — `FormatRupiah` (format & parsing nominal rupiah) dan `GayaDialog` (stylesheet dialog).
- `src/test/` — unit test JUnit 5 untuk metode pembayaran, subclass produk, keranjang, dan format rupiah.

---

## Konfigurasi dan Cara Menjalankan

### 1. Menyiapkan PostgreSQL

Buat database kosong bernama `kasir_db`:

```sql
CREATE DATABASE kasir_db;
```

Aplikasi membuat tabel `produk`, `transaksi` (termasuk kolom `metode_pembayaran` dan `biaya_admin`), dan `detail_transaksi` secara otomatis saat dijalankan, lalu mengisi 6 produk contoh bila belum ada.

### 2. Membuat File Konfigurasi

Salin `database.properties.example` menjadi `database.properties` di folder root proyek, lalu sesuaikan `db.url`, `db.user`, dan `db.password`. File `database.properties` diabaikan oleh Git agar kredensial tidak ikut terunggah. Lokasi lain dapat ditentukan lewat `-Dkasir.config=path/ke/database.properties`.

### 3. Menjalankan Aplikasi

```powershell
.\mvnw.cmd javafx:run
```

### 4. Menjalankan Unit Test

```powershell
.\mvnw.cmd test
```
