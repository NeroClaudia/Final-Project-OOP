package com.example.tugasakhirpbo.service;

import com.example.tugasakhirpbo.model.ItemKeranjang;
import com.example.tugasakhirpbo.model.Produk;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Logika keranjang belanja: menambah dan mengurangi item serta menghitung subtotal.
 * Kelas ini tidak bergantung pada JavaFX sehingga mudah diuji.
 */
public class KeranjangBelanja {
    private final List<ItemKeranjang> item = new ArrayList<>();

    public List<ItemKeranjang> getItem() {
        return List.copyOf(item);
    }

    public ItemKeranjang tambah(Produk produk) {
        ItemKeranjang itemAda = item.stream()
                .filter(baris -> baris.getProduk().getId() == produk.getId())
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

    public BigDecimal getTotal() {
        return item.stream()
                .map(ItemKeranjang::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean isKosong() {
        return item.isEmpty();
    }

    public void kosongkan() {
        item.clear();
    }
}
