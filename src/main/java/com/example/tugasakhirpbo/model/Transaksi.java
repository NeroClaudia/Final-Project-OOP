package com.example.tugasakhirpbo.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Ringkasan satu transaksi penjualan yang dibaca dari database untuk halaman riwayat. */
public class Transaksi {
    private final long id;
    private final LocalDateTime waktu;
    private final String lokasi;
    private final String metodePembayaran;
    private final BigDecimal biayaAdmin;
    private final BigDecimal total;
    private final BigDecimal pembayaran;

    public Transaksi(long id, LocalDateTime waktu, String lokasi, String metodePembayaran,
                     BigDecimal biayaAdmin, BigDecimal total, BigDecimal pembayaran) {
        this.id = id;
        this.waktu = waktu;
        this.lokasi = lokasi;
        this.metodePembayaran = metodePembayaran;
        this.biayaAdmin = biayaAdmin;
        this.total = total;
        this.pembayaran = pembayaran;
    }

    public long getId() {
        return id;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    /** Lokasi layanan transaksi: nama meja (misalnya "Meja 1") atau "Take Away". */
    public String getLokasi() {
        return lokasi;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public BigDecimal getBiayaAdmin() {
        return biayaAdmin;
    }

    /** Total tagihan, yaitu subtotal barang ditambah biaya admin. */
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
