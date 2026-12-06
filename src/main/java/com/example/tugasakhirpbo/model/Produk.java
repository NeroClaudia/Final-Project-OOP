package com.example.tugasakhirpbo.model;

import java.math.BigDecimal;

public class Produk {
    private final int id;
    private final String nama;
    private final String kategori;
    private final BigDecimal harga;

    public Produk(int id, String nama, String kategori, BigDecimal harga) {
        this.id = id;
        this.nama = nama;
        this.kategori = kategori;
        this.harga = harga;
    }

    public int getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getKategori() {
        return kategori;
    }

    public BigDecimal getHarga() {
        return harga;
    }
}
