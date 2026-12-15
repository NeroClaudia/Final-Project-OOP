package com.example.tugasakhirpbo.pembayaran;

import java.math.BigDecimal;

/**
 * Kontrak (interface) untuk semua metode pembayaran di kasir.
 *
 * <p>Setiap metode pembayaran, baik tunai maupun digital, wajib menyediakan perilaku yang
 * sama: punya nama, menentukan biaya admin, dan memproses uang yang diterima. Controller
 * hanya mengenal tipe {@code MetodePembayaran}, sehingga metode baru bisa ditambahkan tanpa
 * mengubah kode GUI (polymorphism).</p>
 */
public interface MetodePembayaran {

    /** Nama metode yang ditampilkan di GUI dan disimpan ke database. */
    String getNama();

    /**
     * Menentukan apakah kasir perlu mengetik nominal uang yang diterima.
     * Tunai membutuhkan nominal, sedangkan pembayaran digital otomatis sebesar tagihan.
     */
    boolean butuhInputNominal();

    /** Biaya tambahan yang dibebankan oleh metode ini terhadap subtotal belanja. */
    BigDecimal hitungBiayaAdmin(BigDecimal subtotal);

    /**
     * Memproses pembayaran dan mengembalikan jumlah uang yang benar-benar diterima.
     *
     * @param totalTagihan subtotal belanja ditambah biaya admin
     * @param nominalInput nominal yang diketik kasir; boleh {@code null} jika
     *                     {@link #butuhInputNominal()} bernilai {@code false}
     * @return jumlah uang yang diterima dari pelanggan
     * @throws PembayaranDitolakException jika pembayaran tidak memenuhi syarat metode ini
     */
    BigDecimal prosesPembayaran(BigDecimal totalTagihan, BigDecimal nominalInput)
            throws PembayaranDitolakException;

    /** Total yang harus dibayar pelanggan: subtotal ditambah biaya admin metode ini. */
    default BigDecimal hitungTotalTagihan(BigDecimal subtotal) {
        return subtotal.add(hitungBiayaAdmin(subtotal));
    }

    /** Kembalian yang diberikan kepada pelanggan, tidak pernah bernilai negatif. */
    default BigDecimal hitungKembalian(BigDecimal totalTagihan, BigDecimal jumlahDibayar) {
        return jumlahDibayar.subtract(totalTagihan).max(BigDecimal.ZERO);
    }
}
