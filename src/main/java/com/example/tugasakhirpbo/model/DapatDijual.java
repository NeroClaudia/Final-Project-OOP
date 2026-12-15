package com.example.tugasakhirpbo.model;

import java.math.BigDecimal;

/**
 * Kontrak (interface) bagi objek yang boleh dijual dan dimasukkan ke keranjang belanja.
 *
 * <p>Hanya kelas yang mengimplementasikan {@code DapatDijual} (seperti {@link Makanan} dan
 * {@link Minuman}) yang dapat masuk ke {@code KeranjangBelanja}. Objek fasilitas seperti
 * {@link Meja} tidak mengimplementasikan kontrak ini sehingga secara tipe data tidak mungkin
 * masuk ke keranjang.</p>
 */
public interface DapatDijual {

    /** ID produk di database. */
    int getId();

    /** Kunci unik untuk membedakan varian item di keranjang (misalnya minuman Reguler vs Large). */
    default String getKunciItem() {
        return String.valueOf(getId());
    }

    /** Nama produk yang ditampilkan di keranjang dan struk (dapat menyertakan varian). */
    String getNamaTampil();

    /** Kategori produk. */
    String getKategori();

    /** Harga dasar sebelum pajak atau biaya tambahan khusus jenis produk. */
    BigDecimal getHargaDasar();

    /**
     * Biaya tambahan per unit yang rumusnya berbeda untuk setiap jenis produk
     * (misalnya PB1 dan kemasan pada makanan, atau tambahan ukuran pada minuman).
     *
     * @param takeAway {@code true} jika pesanan dibungkus (tanpa meja)
     */
    BigDecimal hitungBiayaTambahan(boolean takeAway);

    /** Harga jual akhir per unit: harga dasar ditambah biaya tambahan. */
    default BigDecimal hitungHargaJual(boolean takeAway) {
        return getHargaDasar().add(hitungBiayaTambahan(takeAway));
    }

    /** Keterangan singkat mengenai aturan harga atau varian item. */
    String getRincianHarga(boolean takeAway);
}
