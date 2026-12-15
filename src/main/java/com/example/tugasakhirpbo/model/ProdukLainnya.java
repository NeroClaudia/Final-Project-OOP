package com.example.tugasakhirpbo.model;

import java.math.BigDecimal;

/**
 * Produk dengan kategori selain makanan dan minuman.
 * Dipakai agar data lama di database dengan kategori lain tetap bisa ditampilkan.
 */
public class ProdukLainnya extends Produk {
    private final String kategori;

    public ProdukLainnya(int id, String nama, String kategori, BigDecimal harga) {
        super(id, nama, harga);
        this.kategori = kategori == null || kategori.isBlank() ? "Lainnya" : kategori.trim();
    }

    @Override
    public String getKategori() {
        return kategori;
    }

    @Override
    public String getKeterangan() {
        return "Produk pelengkap";
    }
}
