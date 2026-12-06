package com.example.tugasakhirpbo.model;

import java.math.BigDecimal;

public class ItemKeranjang {
    private final Produk produk;
    private int jumlah;

    public ItemKeranjang(Produk produk) {
        this.produk = produk;
        this.jumlah = 1;
    }

    public Produk getProduk() {
        return produk;
    }

    public String getNamaProduk() {
        return produk.getNama();
    }

    public int getJumlah() {
        return jumlah;
    }

    public BigDecimal getSubtotal() {
        return produk.getHarga().multiply(BigDecimal.valueOf(jumlah));
    }

    public void tambahJumlah() {
        jumlah++;
    }
}
