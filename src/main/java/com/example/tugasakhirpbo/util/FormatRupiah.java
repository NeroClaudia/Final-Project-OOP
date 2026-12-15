package com.example.tugasakhirpbo.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.regex.Pattern;

/** Utilitas untuk menampilkan dan membaca nominal dalam format rupiah. */
public final class FormatRupiah {
    private static final NumberFormat FORMAT = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
    /** Angka dengan titik sebagai pemisah ribuan, misalnya 50.000 atau 1.250.000. */
    private static final Pattern RIBUAN_DENGAN_TITIK = Pattern.compile("\\d{1,3}(\\.\\d{3})+");

    private FormatRupiah() {
    }

    public static String format(BigDecimal nominal) {
        return FORMAT.format(nominal);
    }

    /**
     * Membaca nominal yang diketik kasir. Format yang diterima antara lain
     * {@code 50000}, {@code 50.000}, {@code Rp 50.000}, dan {@code 50.000,50}.
     *
     * @throws NumberFormatException jika teks kosong, bukan angka, atau bernilai negatif
     */
    public static BigDecimal parse(String teks) {
        if (teks == null) {
            throw new NumberFormatException("Nominal kosong.");
        }
        String angka = teks.replaceAll("(?i)rp", "").replace(" ", "").trim();
        if (angka.isEmpty()) {
            throw new NumberFormatException("Nominal kosong.");
        }

        if (angka.contains(",")) {
            // Format Indonesia: titik = ribuan, koma = desimal.
            angka = angka.replace(".", "").replace(",", ".");
        } else if (RIBUAN_DENGAN_TITIK.matcher(angka).matches()) {
            angka = angka.replace(".", "");
        }

        BigDecimal hasil = new BigDecimal(angka);
        if (hasil.signum() < 0) {
            throw new NumberFormatException("Nominal tidak boleh negatif.");
        }
        return hasil;
    }
}
