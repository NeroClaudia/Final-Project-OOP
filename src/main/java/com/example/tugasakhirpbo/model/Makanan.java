package com.example.tugasakhirpbo.model;

import java.math.BigDecimal;

/** Produk berkategori makanan. */
public class Makanan extends Produk {

    public Makanan(int id, String nama, BigDecimal harga) {
        super(id, nama, harga);
    }

    @Override
    public String getKategori() {
        return "Makanan";
    }

    @Override
    public String getKeterangan() {
        return "Disajikan hangat";
    }
}
