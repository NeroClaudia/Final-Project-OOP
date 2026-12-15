package com.example.tugasakhirpbo.pembayaran;

import java.math.BigDecimal;

/** Pembayaran digital melalui QRIS. Tidak ada biaya admin untuk pelanggan. */
public class PembayaranQris extends PembayaranDigital {

    @Override
    public String getNama() {
        return "QRIS";
    }

    @Override
    public BigDecimal hitungBiayaAdmin(BigDecimal subtotal) {
        return BigDecimal.ZERO;
    }
}
