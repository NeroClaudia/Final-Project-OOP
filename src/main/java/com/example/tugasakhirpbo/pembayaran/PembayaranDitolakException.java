package com.example.tugasakhirpbo.pembayaran;

/**
 * Dilempar ketika pembayaran tidak memenuhi syarat metode yang dipilih,
 * misalnya uang tunai kurang dari total tagihan.
 */
public class PembayaranDitolakException extends Exception {
    public PembayaranDitolakException(String pesan) {
        super(pesan);
    }
}
