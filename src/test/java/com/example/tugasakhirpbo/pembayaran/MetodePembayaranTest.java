package com.example.tugasakhirpbo.pembayaran;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Menguji bahwa setiap implementasi MetodePembayaran berperilaku sesuai aturannya. */
class MetodePembayaranTest {
    private static final BigDecimal SUBTOTAL = new BigDecimal("35000");

    @Test
    void tunaiMenghitungKembalian() throws PembayaranDitolakException {
        MetodePembayaran metode = new PembayaranTunai();
        BigDecimal tagihan = metode.hitungTotalTagihan(SUBTOTAL);

        BigDecimal dibayar = metode.prosesPembayaran(tagihan, new BigDecimal("50000"));

        assertTrue(metode.butuhInputNominal());
        assertEquals(0, tagihan.compareTo(SUBTOTAL));
        assertEquals(0, metode.hitungKembalian(tagihan, dibayar).compareTo(new BigDecimal("15000")));
    }

    @Test
    void tunaiMenolakUangKurang() {
        MetodePembayaran metode = new PembayaranTunai();
        assertThrows(PembayaranDitolakException.class,
                () -> metode.prosesPembayaran(SUBTOTAL, new BigDecimal("20000")));
        assertThrows(PembayaranDitolakException.class,
                () -> metode.prosesPembayaran(SUBTOTAL, null));
    }

    @Test
    void qrisDibayarPasTanpaBiaya() throws PembayaranDitolakException {
        MetodePembayaran metode = new PembayaranQris();
        BigDecimal tagihan = metode.hitungTotalTagihan(SUBTOTAL);

        BigDecimal dibayar = metode.prosesPembayaran(tagihan, null);

        assertFalse(metode.butuhInputNominal());
        assertEquals(0, tagihan.compareTo(SUBTOTAL));
        assertEquals(0, dibayar.compareTo(tagihan));
        assertEquals(0, metode.hitungKembalian(tagihan, dibayar).signum());
    }

    @Test
    void kartuDebitMenambahBiayaAdmin() throws PembayaranDitolakException {
        MetodePembayaran metode = new PembayaranKartuDebit();
        BigDecimal tagihan = metode.hitungTotalTagihan(SUBTOTAL);

        // Nominal yang diketik diabaikan karena pembayaran digital selalu pas.
        BigDecimal dibayar = metode.prosesPembayaran(tagihan, new BigDecimal("999999"));

        assertEquals(0, tagihan.compareTo(new BigDecimal("36000")));
        assertEquals(0, dibayar.compareTo(tagihan));
    }

    @Test
    void satuTipeReferensiBerperilakuBerbeda() {
        // Polymorphism: tipe referensi sama, hasil berbeda sesuai objek aslinya.
        List<MetodePembayaran> semuaMetode = List.of(
                new PembayaranTunai(), new PembayaranQris(), new PembayaranKartuDebit());

        List<BigDecimal> biaya = semuaMetode.stream()
                .map(metode -> metode.hitungBiayaAdmin(SUBTOTAL))
                .toList();

        assertEquals(0, biaya.get(0).signum());
        assertEquals(0, biaya.get(1).signum());
        assertEquals(0, biaya.get(2).compareTo(PembayaranKartuDebit.BIAYA_ADMIN));
    }
}
