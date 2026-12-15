package com.example.tugasakhirpbo.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Satu baris di keranjang belanja: menyimpan objek bertipe {@link DapatDijual} beserta jumlahnya.
 *
 * <p>Karena hanya menerima {@link DapatDijual}, fasilitas seperti {@link Meja} tidak dapat
 * dibungkus menjadi item keranjang.</p>
 */
public class ItemKeranjang {
    private final DapatDijual produk;
    private int jumlah = 1;

    public ItemKeranjang(DapatDijual produk) {
        this.produk = Objects.requireNonNull(produk, "Produk tidak boleh null.");
    }

    public DapatDijual getProduk() {
        return produk;
    }

    public int getJumlah() {
        return jumlah;
    }

    /** Harga jual per unit (polimorfik: makanan kena PB1/kemasan, minuman ikut ukuran). */
    public BigDecimal getHargaSatuan(boolean takeAway) {
        return produk.hitungHargaJual(takeAway);
    }

    /** Subtotal baris ini sesuai mode layanan (dine-in atau take away). */
    public BigDecimal getSubtotal(boolean takeAway) {
        return getHargaSatuan(takeAway).multiply(BigDecimal.valueOf(jumlah));
    }

    /** Subtotal default untuk mode makan di tempat (dine-in). */
    public BigDecimal getSubtotal() {
        return getSubtotal(false);
    }

    public void tambahJumlah() {
        jumlah++;
    }

    public void kurangiJumlah() {
        if (jumlah > 0) {
            jumlah--;
        }
    }

    public boolean isKosong() {
        return jumlah == 0;
    }
}
