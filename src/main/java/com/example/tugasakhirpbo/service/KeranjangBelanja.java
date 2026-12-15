package com.example.tugasakhirpbo.service;

import com.example.tugasakhirpbo.model.DapatDijual;
import com.example.tugasakhirpbo.model.ItemKeranjang;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Logika keranjang belanja: hanya menerima objek bertipe {@link DapatDijual},
 * mengelola jumlah item, serta menghitung total secara polimorfik.
 *
 * <p>Perhitungan subtotal otomatis mengikuti aturan masing-masing item (misalnya makanan
 * menambah biaya kemasan saat {@code takeAway} aktif, sedangkan minuman tetap mengikuti
 * ukuran gelasnya).</p>
 */
public class KeranjangBelanja {
    private final List<ItemKeranjang> item = new ArrayList<>();
    private boolean takeAway;

    public List<ItemKeranjang> getItem() {
        return List.copyOf(item);
    }

    public boolean isTakeAway() {
        return takeAway;
    }

    public void setTakeAway(boolean takeAway) {
        this.takeAway = takeAway;
    }

    public ItemKeranjang tambah(DapatDijual produk) {
        ItemKeranjang itemAda = item.stream()
                .filter(baris -> baris.getProduk().getKunciItem().equals(produk.getKunciItem()))
                .findFirst()
                .orElse(null);
        if (itemAda == null) {
            itemAda = new ItemKeranjang(produk);
            item.add(itemAda);
        } else {
            itemAda.tambahJumlah();
        }
        return itemAda;
    }

    public boolean kurangi(ItemKeranjang itemKeranjang) {
        if (!item.contains(itemKeranjang)) {
            return false;
        }
        itemKeranjang.kurangiJumlah();
        if (itemKeranjang.isKosong()) {
            item.remove(itemKeranjang);
            return false;
        }
        return true;
    }

    /** Menghitung subtotal semua item keranjang berdasarkan harga jual polimorfik tiap item. */
    public BigDecimal getTotal() {
        return item.stream()
                .map(baris -> baris.getSubtotal(takeAway))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean isKosong() {
        return item.isEmpty();
    }

    public void kosongkan() {
        item.clear();
    }
}
