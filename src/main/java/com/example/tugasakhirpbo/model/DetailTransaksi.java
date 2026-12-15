package com.example.tugasakhirpbo.model;

import java.math.BigDecimal;

/** Satu barang di dalam transaksi yang sudah tersimpan, dipakai pada halaman riwayat. */
public class DetailTransaksi {
    private final String namaProduk;
    private final BigDecimal harga;
    private final int jumlah;
    private final BigDecimal subtotal;

    public DetailTransaksi(String namaProduk, BigDecimal harga, int jumlah, BigDecimal subtotal) {
        this.namaProduk = namaProduk;
        this.harga = harga;
        this.jumlah = jumlah;
        this.subtotal = subtotal;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public BigDecimal getHarga() {
        return harga;
    }

    public int getJumlah() {
        return jumlah;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }
}
