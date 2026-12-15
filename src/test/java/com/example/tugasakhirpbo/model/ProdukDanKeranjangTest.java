package com.example.tugasakhirpbo.model;

import com.example.tugasakhirpbo.service.KeranjangBelanja;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Menguji perbedaan perilaku Makanan, Minuman, Meja, kontrak DapatDijual, dan keranjang. */
class ProdukDanKeranjangTest {

    @Test
    void factoryHanyaMenerimaProdukYangDapatDijual() {
        Produk burger = Produk.buat(1, "Burger", "Makanan", new BigDecimal("20000"));
        Produk kopi = Produk.buat(2, "Kopi", "minuman", new BigDecimal("10000"));

        assertInstanceOf(Makanan.class, burger);
        assertInstanceOf(DapatDijual.class, burger);
        assertInstanceOf(Minuman.class, kopi);
        assertInstanceOf(DapatDijual.class, kopi);

        // Kategori non-menu seperti Meja ditolak karena bukan produk yang dijual.
        assertThrows(IllegalArgumentException.class,
                () -> Produk.buat(99, "Meja 1", "Meja", BigDecimal.ZERO));
    }

    @Test
    void mejaBukanDapatDijualDanMengelolaStatus() {
        Meja meja = new Meja(1, 4);

        assertFalse(meja instanceof DapatDijual);
        assertFalse(meja.isTerisi());
        assertEquals("Meja 1", meja.getNama());

        meja.tempati();
        assertTrue(meja.isTerisi());

        meja.kosongkan();
        assertFalse(meja.isTerisi());
    }

    @Test
    void makananDanMinumanMemilikiRumusHargaBerbeda() {
        Makanan burger = new Makanan(1, "Burger", new BigDecimal("20000"));
        Minuman esTehReguler = new Minuman(2, "Es Teh", new BigDecimal("5000"), Minuman.Ukuran.REGULER);
        Minuman esTehLarge = esTehReguler.denganUkuran(Minuman.Ukuran.LARGE);

        // Makanan: +PB1 10% (2000) saat dine-in, +PB1 10% + kemasan 2000 saat take away.
        assertEquals(0, burger.hitungHargaJual(false).compareTo(new BigDecimal("22000")));
        assertEquals(0, burger.hitungHargaJual(true).compareTo(new BigDecimal("24000")));

        // Minuman: tidak kena PB1 maupun kemasan take away; hanya +3000 jika ukuran Large.
        assertEquals(0, esTehReguler.hitungHargaJual(false).compareTo(new BigDecimal("5000")));
        assertEquals(0, esTehReguler.hitungHargaJual(true).compareTo(new BigDecimal("5000")));
        assertEquals(0, esTehLarge.hitungHargaJual(false).compareTo(new BigDecimal("8000")));
        assertEquals(0, esTehLarge.hitungHargaJual(true).compareTo(new BigDecimal("8000")));
    }

    @Test
    void keranjangMenghitungTotalPolimorfikDanMembedakanUkuranMinuman() {
        KeranjangBelanja keranjang = new KeranjangBelanja();
        Makanan burger = new Makanan(1, "Burger", new BigDecimal("20000"));
        Minuman kopiReguler = new Minuman(2, "Kopi", new BigDecimal("10000"), Minuman.Ukuran.REGULER);
        Minuman kopiLarge = kopiReguler.denganUkuran(Minuman.Ukuran.LARGE);

        keranjang.tambah(burger);
        keranjang.tambah(burger);
        ItemKeranjang itemReguler = keranjang.tambah(kopiReguler);
        keranjang.tambah(kopiLarge);

        // Kopi Reguler dan Kopi Large menjadi baris terpisah.
        assertEquals(3, keranjang.getItem().size());
        // Dine-in: 2 * 22.000 + 10.000 + 13.000 = 67.000
        assertEquals(0, keranjang.getTotal().compareTo(new BigDecimal("67000")));

        // Take away: hanya 2 porsi makanan yang bertambah kemasan Rp2.000 (+4.000 -> 71.000).
        keranjang.setTakeAway(true);
        assertEquals(0, keranjang.getTotal().compareTo(new BigDecimal("71000")));

        assertFalse(keranjang.kurangi(itemReguler));
        assertEquals(2, keranjang.getItem().size());

        keranjang.kosongkan();
        assertTrue(keranjang.isKosong());
    }
}
