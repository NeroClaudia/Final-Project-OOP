# Kasir Sederhana (Point of Sale)

Aplikasi kasir desktop berbasis **JavaFX** dan **PostgreSQL** untuk proyek akhir Pemrograman Berorientasi Objek (PBO). Aplikasi ini mendukung pengelolaan katalog makanan & minuman dengan aturan harga masing-masing, pemilihan fasilitas meja / take away, keranjang belanja, metode pembayaran (Tunai, QRIS, Kartu Debit), serta pencatatan riwayat transaksi.

## Tampilan Aplikasi

### Jendela Kasir Utama
![Tampilan Kasir Utama](docs/screenshot-kasir.png)

### Jendela Riwayat Transaksi
![Tampilan Riwayat Transaksi](docs/screenshot-riwayat.png)

---

## Desain OOP yang Diterapkan

Aplikasi ini menerapkan **Interface**, **Abstract Class**, **Polymorphism**, dan **Encapsulation** dengan pemisahan perilaku bisnis yang nyata:

1. **Interface — `DapatDijual` dan `MetodePembayaran`**
   - **`DapatDijual`** (`model/DapatDijual.java`) menetapkan kontrak bagi objek yang **boleh dijual dan masuk ke `KeranjangBelanja`**. Hanya `Makanan` dan `Minuman` (melalui `Produk`) yang mengimplementasikan kontrak ini. Objek fasilitas seperti **`Meja`** (`model/Meja.java`) sengaja **tidak** mengimplementasikan `DapatDijual`, sehingga secara tipe data mustahil dimasukkan ke keranjang—perannya adalah memilih lokasi dine-in dan melacak status `Tersedia` / `Terisi`.
   - **`MetodePembayaran`** (`pembayaran/MetodePembayaran.java`) menetapkan kontrak bersama untuk semua jenis pembayaran (`getNama()`, `butuhInputNominal()`, `hitungBiayaAdmin()`, `prosesPembayaran()`, `hitungTotalTagihan()`, `hitungKembalian()`). `PembayaranTunai` mengimplementasikannya langsung dengan validasi nominal dan perhitungan kembalian.

2. **Abstract Class — `Produk` dan `PembayaranDigital`**
   - **`Produk`** (`model/Produk.java`, mengimplementasikan `DapatDijual`) menjadi kerangka dasar item menu. Factory `Produk.buat(...)` hanya menerima kategori `Makanan` dan `Minuman` serta menolak kategori non-menu (seperti `Meja`). Kedua subclass memiliki **atribut dan rumus perhitungan harga yang benar-benar berbeda**:
     - **`Makanan`**: dikenai pajak restoran **PB1 10%** dari harga dasar, ditambah **biaya kemasan Rp2.000/porsi** apabila pesanan dibungkus (*Take Away*).
     - **`Minuman`**: memiliki atribut **`Ukuran`** (`REGULER` +Rp0, `LARGE` +Rp3.000), bebas pajak PB1 makanan, dan tidak dikenai biaya kemasan *Take Away*.
   - **`PembayaranDigital`** (`pembayaran/PembayaranDigital.java`) menyatukan perilaku bersama pembayaran non-tunai (tanpa input nominal, dibayar pas sesuai tagihan). Subclass konkret **`PembayaranQris`** (admin Rp0) dan **`PembayaranKartuDebit`** (admin Rp1.000) cukup menentukan nama dan biaya adminnya.

3. **Polymorphism**
   - `KeranjangBelanja` hanya mengenal tipe `DapatDijual` dan memanggil `item.getSubtotal(takeAway)` secara polimorfik. Saat mode *Take Away* dicentang, subtotal seluruh `Makanan` otomatis bertambah biaya kemasan Rp2.000 sementara `Minuman` tetap mengikuti ukuran gelasnya.
   - `MainController` memegang metode pembayaran melalui satu tipe referensi `ComboBox<MetodePembayaran>`, sehingga pemanggilan `hitungBiayaAdmin(...)`, `butuhInputNominal()`, dan `prosesPembayaran(...)` mengeksekusi perilaku berbeda sesuai objek aslinya (Tunai, QRIS, atau Kartu Debit).

4. **Encapsulation**
   Seluruh field pada model (`Produk`, `Makanan`, `Minuman`, `Meja`, `ItemKeranjang`, `Transaksi`, `DetailTransaksi`) dan `KeranjangBelanja` bersifat `private` dan hanya diakses melalui method publik.

### Diagram Kelas OOP

```mermaid
classDiagram
    class DapatDijual {
        <<interface>>
        +getId() int
        +getKunciItem() String
        +getNamaTampil() String
        +getHargaDasar() BigDecimal
        +hitungBiayaTambahan(takeAway) BigDecimal
        +hitungHargaJual(takeAway) BigDecimal
        +getRincianHarga(takeAway) String
    }

    class Produk {
        <<abstract>>
        -id int
        -nama String
        -hargaDasar BigDecimal
        +buat(id, nama, kategori, harga)$ Produk
        +getKategori()* String
        +hitungBiayaTambahan(takeAway)* BigDecimal
        +getRincianHarga(takeAway)* String
    }

    class Makanan {
        +TARIF_PB1 BigDecimal
        +BIAYA_KEMASAN BigDecimal
        +hitungPajak() BigDecimal
        +hitungBiayaTambahan(takeAway) BigDecimal
    }

    class Minuman {
        -ukuran Ukuran
        +denganUkuran(ukuranBaru) Minuman
        +hitungBiayaTambahan(takeAway) BigDecimal
    }

    class Meja {
        -nomor int
        -kapasitas int
        -terisi boolean
        +tempati() void
        +kosongkan() void
        +isTerisi() boolean
    }

    DapatDijual <|.. Produk
    Produk <|-- Makanan
    Produk <|-- Minuman
    note for Meja "Bukan DapatDijual:\ntidak bisa masuk keranjang"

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
```

---

## Alur Program

1. **Inisialisasi**: `MainApp` membuka jendela utama (`hello-view.fxml`). `MainController` menyiapkan tabel PostgreSQL melalui `KasirDatabase.siapkanDatabase()`, memuat produk (`Makanan` & `Minuman`) ke `KatalogProdukView`, menyiapkan daftar fasilitas `Meja`, dan mengisi `ComboBox<MetodePembayaran>`.
2. **Pemilihan Menu**: Pada kartu `Minuman`, kasir dapat memilih ukuran **Reguler** atau **Large (+Rp3.000)** sebelum menekan **+ Tambah**. Pada kartu `Makanan`, harga sudah menampilkan komponen **PB1 10%** (serta biaya kemasan jika *Take Away* aktif). Item masuk ke `KeranjangBelanja` melalui kontrak `DapatDijual`.
3. **Pemilihan Meja / Take Away**: Kasir memilih fasilitas **Meja** (Meja 1–5) atau mencentang **Take Away (+Kemasan)**. Saat *Take Away* aktif, pilihan meja dinonaktifkan dan subtotal seluruh makanan otomatis menyesuaikan biaya kemasan.
4. **Pembayaran**: Kasir memilih **Tunai**, **QRIS**, atau **Kartu Debit**. Biaya admin, total tagihan, validasi nominal (`50000`, `50.000`, `Rp 50.000`), dan kembalian dihitung secara polimorfik. Transaksi dan detail barang disimpan dalam satu transaksi SQL (dengan rollback jika gagal), dan meja yang dipakai ditandai **Terisi** (bisa dikosongkan kembali dengan tombol **Kosongkan**).
5. **Riwayat Transaksi**: Tombol **Riwayat Transaksi** membuka jendela kedua (`riwayat-view.fxml`) yang menampilkan semua transaksi lengkap dengan lokasi (meja / Take Away), metode pembayaran, biaya admin, serta rincian barang.

---

## Struktur Program

- `MainApp` — titik masuk aplikasi JavaFX.
- `model/` — `DapatDijual` (interface), `Produk` (abstract), `Makanan`, `Minuman`, `Meja` (fasilitas non-jual), `ItemKeranjang`, `Transaksi`, dan `DetailTransaksi`.
- `pembayaran/` — `MetodePembayaran` (interface), `PembayaranTunai`, `PembayaranDigital` (abstract), `PembayaranQris`, `PembayaranKartuDebit`, dan `PembayaranDitolakException`.
- `service/` — `KeranjangBelanja` mengelola item bertipe `DapatDijual`, mode layanan, dan perhitungan total polimorfik.
- `controller/` — `MainController`, `KatalogProdukView`, `KeranjangTableView`, dan `RiwayatController`.
- `database/` — `KasirDatabase` (CRUD & migrasi tabel otomatis) dan `KoneksiDatabase` (pembacaan `database.properties`).
- `util/` — `FormatRupiah` (format & parsing nominal rupiah) dan `GayaDialog` (stylesheet dialog).
- `src/test/` — 11 unit test JUnit 5 untuk kontrak `DapatDijual`, `Meja`, `Makanan`, `Minuman`, `KeranjangBelanja`, `MetodePembayaran`, dan `FormatRupiah`.

---

## Konfigurasi dan Cara Menjalankan

### 1. Menyiapkan PostgreSQL

Buat database kosong bernama `kasir_db`:

```sql
CREATE DATABASE kasir_db;
```

Aplikasi membuat tabel `produk`, `transaksi` (termasuk kolom `lokasi`, `metode_pembayaran`, dan `biaya_admin`), dan `detail_transaksi` secara otomatis saat dijalankan, lalu mengisi 6 produk contoh bila belum ada.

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
