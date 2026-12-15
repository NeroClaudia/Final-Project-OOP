package com.example.tugasakhirpbo.pembayaran;

import java.math.BigDecimal;

/**
 * Kerangka dasar (abstract class) untuk semua pembayaran non-tunai.
 *
 * <p>Pembayaran digital selalu dibayar pas sesuai tagihan, sehingga tidak perlu input nominal
 * dan tidak ada kembalian. Perilaku bersama itu ditulis sekali di sini, sedangkan subclass
 * hanya menentukan nama dan biaya admin masing-masing.</p>
 */
public abstract class PembayaranDigital implements MetodePembayaran {

    @Override
    public final boolean butuhInputNominal() {
        return false;
    }

    /**
     * Pembayaran digital otomatis sebesar total tagihan. Nominal yang diketik kasir diabaikan.
     */
    @Override
    public final BigDecimal prosesPembayaran(BigDecimal totalTagihan, BigDecimal nominalInput)
            throws PembayaranDitolakException {
        if (totalTagihan.signum() <= 0) {
            throw new PembayaranDitolakException("Total tagihan harus lebih dari nol.");
        }
        return totalTagihan;
    }

    /** Wajib diisi subclass: nama layanan pembayaran digital. */
    @Override
    public abstract String getNama();

    /** Wajib diisi subclass: biaya admin yang berlaku untuk layanan ini. */
    @Override
    public abstract BigDecimal hitungBiayaAdmin(BigDecimal subtotal);

    @Override
    public String toString() {
        return getNama();
    }
}
