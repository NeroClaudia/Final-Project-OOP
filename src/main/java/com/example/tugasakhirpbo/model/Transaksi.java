package com.example.tugasakhirpbo.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaksi {
    private final long id;
    private final LocalDateTime waktu;
    private final BigDecimal total;
    private final BigDecimal pembayaran;

    public Transaksi(long id, LocalDateTime waktu, BigDecimal total, BigDecimal pembayaran) {
        this.id = id;
        this.waktu = waktu;
        this.total = total;
        this.pembayaran = pembayaran;
    }

    public long getId() {
        return id;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public BigDecimal getPembayaran() {
        return pembayaran;
    }

    public BigDecimal getKembalian() {
        return pembayaran.subtract(total);
    }
}
