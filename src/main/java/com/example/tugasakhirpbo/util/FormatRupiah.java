package com.example.tugasakhirpbo.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public final class FormatRupiah {
    private static final NumberFormat FORMAT = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    private FormatRupiah() {
    }

    public static String format(BigDecimal nominal) {
        return FORMAT.format(nominal);
    }
}
