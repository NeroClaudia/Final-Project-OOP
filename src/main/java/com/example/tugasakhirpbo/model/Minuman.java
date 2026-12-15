package com.example.tugasakhirpbo.model;

import java.math.BigDecimal;

/**
 * Produk berkategori minuman.
 *
 * <p>Memiliki atribut dan aturan harga khusus yang berbeda dari makanan:
 * mendukung pilihan ukuran gelas ({@link Ukuran#REGULER} atau {@link Ukuran#LARGE} dengan
 * tambahan Rp3.000), bebas pajak PB1 makanan, dan tidak dikenai biaya kemasan take away.</p>
 */
public class Minuman extends Produk {

    /** Pilihan ukuran gelas minuman beserta tambahan biayanya. */
    public enum Ukuran {
        REGULER("Reguler", BigDecimal.ZERO),
        LARGE("Large (+Rp3.000)", new BigDecimal("3000"));

        private final String label;
        private final BigDecimal biayaTambahan;

        Ukuran(String label, BigDecimal biayaTambahan) {
            this.label = label;
            this.biayaTambahan = biayaTambahan;
        }

        public String getLabelSingkat() {
            return this == LARGE ? "Large" : "Reguler";
        }

        public BigDecimal getBiayaTambahan() {
            return biayaTambahan;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private final Ukuran ukuran;

    public Minuman(int id, String nama, BigDecimal hargaDasar) {
        this(id, nama, hargaDasar, Ukuran.REGULER);
    }

    public Minuman(int id, String nama, BigDecimal hargaDasar, Ukuran ukuran) {
        super(id, nama, hargaDasar);
        this.ukuran = ukuran == null ? Ukuran.REGULER : ukuran;
    }

    public Ukuran getUkuran() {
        return ukuran;
    }

    /** Membuat salinan minuman ini dengan ukuran gelas tertentu. */
    public Minuman denganUkuran(Ukuran ukuranBaru) {
        return new Minuman(getId(), getNama(), getHargaDasar(), ukuranBaru);
    }

    @Override
    public String getKunciItem() {
        return getId() + "-" + ukuran.name();
    }

    @Override
    public String getNamaTampil() {
        return getNama() + " (" + ukuran.getLabelSingkat() + ")";
    }

    @Override
    public String getKategori() {
        return "Minuman";
    }

    @Override
    public BigDecimal hitungBiayaTambahan(boolean takeAway) {
        return ukuran.getBiayaTambahan();
    }

    @Override
    public String getRincianHarga(boolean takeAway) {
        return ukuran == Ukuran.LARGE ? "Ukuran Large (+Rp3.000)" : "Ukuran Reguler";
    }
}
