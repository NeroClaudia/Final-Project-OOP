package com.example.tugasakhirpbo.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Menguji pembacaan nominal rupiah dari input kasir. */
class FormatRupiahTest {

    private static void assertNominal(String harapan, String input) {
        assertEquals(0, new BigDecimal(harapan).compareTo(FormatRupiah.parse(input)), input);
    }

    @Test
    void menerimaBerbagaiFormatNominal() {
        assertNominal("50000", "50000");
        assertNominal("50000", "50.000");
        assertNominal("50000", "Rp 50.000");
        assertNominal("1250000", "1.250.000");
        assertNominal("50000.5", "50.000,5");
        assertNominal("12.5", "12.5");
    }

    @Test
    void menolakNominalTidakValid() {
        assertThrows(NumberFormatException.class, () -> FormatRupiah.parse(""));
        assertThrows(NumberFormatException.class, () -> FormatRupiah.parse(null));
        assertThrows(NumberFormatException.class, () -> FormatRupiah.parse("abc"));
        assertThrows(NumberFormatException.class, () -> FormatRupiah.parse("-5000"));
    }
}
