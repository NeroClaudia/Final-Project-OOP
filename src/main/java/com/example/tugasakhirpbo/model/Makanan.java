package com.example.tugasakhirpbo.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Produk berkategori makanan.
 *
 * <p>Memiliki aturan harga khusus yang berbeda dari minuman:
 * dikenai pajak restoran (PB1) sebesar 10% dari harga dasar, serta biaya kemasan Rp2.000
 * per porsi apabila pesanan dibungkus (take away).</p>
 */
public class Makanan extends Produk {
    /** Tarif pajak restoran PB1 untuk makanan (10%). */
    public static final BigDecimal TARIF_PB1 = new BigDecimal("0.10");
    /** Biaya kemasan per porsi untuk pesanan take away. */
    public static final BigDecimal BIAYA_KEMASAN = new BigDecimal("2000");

    public Makanan(int id, String nama, BigDecimal hargaDasar) {
        super(id, nama, hargaDasar);
    }

    @Override
    public String getKategori() {
        return "Makanan";
    }

    /** Menghitung pajak PB1 sebesar 10% dari harga dasar. */
    public BigDecimal hitungPajak() {
        return getHargaDasar().multiply(TARIF_PB1).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal hitungBiayaTambahan(boolean takeAway) {
        BigDecimal pajak = hitungPajak();
        return takeAway ? pajak.add(BIAYA_KEMASAN) : pajak;
    }

    @Override
    public String getRincianHarga(boolean takeAway) {
        return takeAway ? "PB1 10% + Kemasan Rp2.000" : "PB1 10%";
    }
}
