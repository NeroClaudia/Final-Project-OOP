package com.example.tugasakhirpbo.model;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * Kerangka dasar (abstract class) untuk semua produk menu yang dijual.
 *
 * <p>Kelas ini mengimplementasikan {@link DapatDijual} sehingga setiap turunannya boleh masuk
 * ke keranjang belanja. Perilaku perhitungan biaya tambahan dan rincian harga dideklarasikan
 * {@code abstract} karena {@link Makanan} dan {@link Minuman} memiliki aturan harga yang
 * benar-benar berbeda.</p>
 */
public abstract class Produk implements DapatDijual {
    private final int id;
    private final String nama;
    private final BigDecimal hargaDasar;

    protected Produk(int id, String nama, BigDecimal hargaDasar) {
        this.id = id;
        this.nama = nama;
        this.hargaDasar = hargaDasar;
    }

    /**
     * Membuat objek produk sesuai kategori di database.
     * Kategori selain {@code Makanan} dan {@code Minuman} (misalnya {@code Meja} atau aset lain)
     * ditolak karena bukan produk menu yang dijual.
     *
     * @throws IllegalArgumentException jika kategori tidak termasuk produk menu yang dapat dijual
     */
    public static Produk buat(int id, String nama, String kategori, BigDecimal harga) {
        String jenis = kategori == null ? "" : kategori.trim().toLowerCase(Locale.ROOT);
        return switch (jenis) {
            case "makanan" -> new Makanan(id, nama, harga);
            case "minuman" -> new Minuman(id, nama, harga);
            default -> throw new IllegalArgumentException(
                    "Kategori \"" + kategori + "\" bukan produk yang dapat dijual.");
        };
    }

    @Override
    public int getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    @Override
    public String getNamaTampil() {
        return nama;
    }

    @Override
    public BigDecimal getHargaDasar() {
        return hargaDasar;
    }

    /** Alias harga dasar untuk tampilan katalog. */
    public BigDecimal getHarga() {
        return hargaDasar;
    }

    @Override
    public abstract String getKategori();

    @Override
    public abstract BigDecimal hitungBiayaTambahan(boolean takeAway);

    @Override
    public abstract String getRincianHarga(boolean takeAway);
}
