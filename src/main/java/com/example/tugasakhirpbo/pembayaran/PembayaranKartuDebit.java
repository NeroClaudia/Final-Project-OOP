package com.example.tugasakhirpbo.pembayaran;

import java.math.BigDecimal;

/** Pembayaran digital dengan kartu debit melalui mesin EDC. Dikenai biaya admin tetap. */
public class PembayaranKartuDebit extends PembayaranDigital {
    /** Biaya admin tetap per transaksi kartu debit. */
    public static final BigDecimal BIAYA_ADMIN = new BigDecimal("1000");

    @Override
    public String getNama() {
        return "Kartu Debit";
    }

    @Override
    public BigDecimal hitungBiayaAdmin(BigDecimal subtotal) {
        return subtotal.signum() > 0 ? BIAYA_ADMIN : BigDecimal.ZERO;
    }
}
