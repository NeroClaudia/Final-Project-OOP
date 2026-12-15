package com.example.tugasakhirpbo.model;

import java.math.BigDecimal;

/** Produk berkategori minuman. */
public class Minuman extends Produk {

    public Minuman(int id, String nama, BigDecimal harga) {
        super(id, nama, harga);
    }

    @Override
    public String getKategori() {
        return "Minuman";
    }

    @Override
    public String getKeterangan() {
        return "Tersedia dingin atau hangat";
    }
}
