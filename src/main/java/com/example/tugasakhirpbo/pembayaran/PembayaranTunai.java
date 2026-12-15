package com.example.tugasakhirpbo.pembayaran;

import java.math.BigDecimal;

/**
 * Pembayaran dengan uang tunai.
 *
 * <p>Kasir mengetik nominal uang yang diterima. Nominal harus sama dengan atau lebih besar
 * dari total tagihan, dan selisihnya dikembalikan sebagai kembalian.</p>
 */
public class PembayaranTunai implements MetodePembayaran {

    @Override
    public String getNama() {
        return "Tunai";
    }

    @Override
    public boolean butuhInputNominal() {
        return true;
    }

    @Override
    public BigDecimal hitungBiayaAdmin(BigDecimal subtotal) {
        return BigDecimal.ZERO;
    }

    @Override
    public BigDecimal prosesPembayaran(BigDecimal totalTagihan, BigDecimal nominalInput)
            throws PembayaranDitolakException {
        if (nominalInput == null) {
            throw new PembayaranDitolakException("Masukkan nominal uang tunai, contoh: 50000 atau 50.000.");
        }
        if (nominalInput.compareTo(totalTagihan) < 0) {
            throw new PembayaranDitolakException(
                    "Uang tunai kurang. Nominal harus sama dengan atau lebih besar dari total tagihan.");
        }
        return nominalInput;
    }

    /** Dipakai oleh ComboBox JavaFX untuk menampilkan nama metode. */
    @Override
    public String toString() {
        return getNama();
    }
}
