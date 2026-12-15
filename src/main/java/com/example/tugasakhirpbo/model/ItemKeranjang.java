package com.example.tugasakhirpbo.model;

import java.math.BigDecimal;

/** Satu baris di keranjang: produk yang dibeli beserta jumlahnya. */
public class ItemKeranjang {
    private final Produk produk;
    private int jumlah = 1;

    public ItemKeranjang(Produk produk) {
        this.produk = produk;
    }

    public Produk getProduk() {
        return produk;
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

    public void kurangiJumlah() {
        if (jumlah > 0) {
            jumlah--;
        }
    }

    public boolean isKosong() {
        return jumlah == 0;
    }
}
