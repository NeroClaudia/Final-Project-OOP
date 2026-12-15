package com.example.tugasakhirpbo.model;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * Kerangka dasar (abstract class) untuk semua produk yang dijual.
 *
 * <p>Data yang dimiliki semua produk (id, nama, harga) disimpan di sini dengan enkapsulasi.
 * Hal yang berbeda untuk tiap jenis produk, yaitu kategori dan keterangan penyajian,
 * dideklarasikan sebagai method abstract sehingga wajib diisi oleh subclass
 * {@link Makanan}, {@link Minuman}, atau {@link ProdukLainnya}.</p>
 */
public abstract class Produk {
    private final int id;
    private final String nama;
    private final BigDecimal harga;

    protected Produk(int id, String nama, BigDecimal harga) {
        this.id = id;
        this.nama = nama;
        this.harga = harga;
    }

    /**
     * Membuat objek produk sesuai kategori yang tersimpan di database.
     * Pemanggil cukup memegang tipe {@code Produk}, apa pun subclass aslinya.
     */
    public static Produk buat(int id, String nama, String kategori, BigDecimal harga) {
        String jenis = kategori == null ? "" : kategori.trim().toLowerCase(Locale.ROOT);
        return switch (jenis) {
            case "makanan" -> new Makanan(id, nama, harga);
            case "minuman" -> new Minuman(id, nama, harga);
            default -> new ProdukLainnya(id, nama, kategori, harga);
        };
    }

    public int getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public BigDecimal getHarga() {
        return harga;
    }

    /** Nama kategori produk, misalnya "Makanan" atau "Minuman". */
    public abstract String getKategori();

    /** Keterangan singkat yang ditampilkan di kartu produk. */
    public abstract String getKeterangan();
}
