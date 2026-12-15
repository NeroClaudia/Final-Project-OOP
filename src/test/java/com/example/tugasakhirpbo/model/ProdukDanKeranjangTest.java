package com.example.tugasakhirpbo.model;

import com.example.tugasakhirpbo.service.KeranjangBelanja;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Menguji factory Produk, subclass-nya, dan perhitungan keranjang. */
class ProdukDanKeranjangTest {

    @Test
    void factoryMemilihSubclassSesuaiKategori() {
        Produk burger = Produk.buat(1, "Burger", "Makanan", new BigDecimal("20000"));
        Produk kopi = Produk.buat(2, "Kopi", "minuman", new BigDecimal("10000"));
        Produk tisu = Produk.buat(3, "Tisu", "Perlengkapan", new BigDecimal("2000"));

        assertInstanceOf(Makanan.class, burger);
        assertInstanceOf(Minuman.class, kopi);
        assertInstanceOf(ProdukLainnya.class, tisu);
        assertEquals("Makanan", burger.getKategori());
        assertEquals("Minuman", kopi.getKategori());
        assertEquals("Perlengkapan", tisu.getKategori());
    }

    @Test
    void keranjangMenggabungkanProdukSamaDanMenghitungTotal() {
        KeranjangBelanja keranjang = new KeranjangBelanja();
        Produk burger = new Makanan(1, "Burger", new BigDecimal("20000"));
        Produk kopi = new Minuman(2, "Kopi", new BigDecimal("10000"));

        keranjang.tambah(burger);
        keranjang.tambah(burger);
        ItemKeranjang itemKopi = keranjang.tambah(kopi);

        assertEquals(2, keranjang.getItem().size());
        assertEquals(0, keranjang.getTotal().compareTo(new BigDecimal("50000")));

        assertFalse(keranjang.kurangi(itemKopi));
        assertEquals(1, keranjang.getItem().size());

        keranjang.kosongkan();
        assertTrue(keranjang.isKosong());
    }
}
