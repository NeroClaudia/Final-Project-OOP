package com.example.tugasakhirpbo.controller;

import com.example.tugasakhirpbo.model.Produk;
import com.example.tugasakhirpbo.util.FormatRupiah;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/** Menampilkan produk sebagai kartu dalam grid dan memfilternya sesuai kolom pencarian. */
final class KatalogProdukView {
    private final TextField txtCari;
    private final GridPane gridProduk;
    private final Consumer<Produk> saatProdukDipilih;
    private List<Produk> produk = List.of();

    KatalogProdukView(TextField txtCari, GridPane gridProduk, Consumer<Produk> saatProdukDipilih) {
        this.txtCari = txtCari;
        this.gridProduk = gridProduk;
        this.saatProdukDipilih = saatProdukDipilih;
        txtCari.textProperty().addListener((observable, lama, baru) -> tampilkanProduk());
    }

    void setProduk(List<Produk> produk) {
        this.produk = List.copyOf(produk);
        tampilkanProduk();
    }

    private void tampilkanProduk() {
        gridProduk.getChildren().clear();
        String kataKunci = txtCari.getText();
        String filter = kataKunci == null ? "" : kataKunci.trim().toLowerCase(Locale.ROOT);

        int index = 0;
        for (Produk item : produk) {
            if (!item.getNama().toLowerCase(Locale.ROOT).contains(filter)) {
                continue;
            }

            gridProduk.add(buatKartu(item), index % 3, index / 3);
            index++;
        }

        if (index == 0) {
            Label kosong = new Label(filter.isEmpty()
                    ? "Belum ada produk di database."
                    : "Tidak ada produk dengan nama \"" + kataKunci.trim() + "\".\n"
                    + "Periksa ejaan atau kosongkan kolom pencarian.");
            kosong.getStyleClass().add("pesan-kosong");
            kosong.setMaxWidth(Double.MAX_VALUE);
            gridProduk.add(kosong, 0, 0, 3, 1);
        }
    }

    private VBox buatKartu(Produk produk) {
        VBox kartu = new VBox(10);
        kartu.setAlignment(Pos.CENTER);
        kartu.setPrefWidth(190);
        kartu.getStyleClass().add("kartu-produk");
        // Produk hanya ditambahkan melalui tombol, bukan dengan mengeklik kartu.

        Label nama = new Label(produk.getNama());
        nama.getStyleClass().add("kartu-nama");
        // getKategori() dan getKeterangan() bersifat polimorfik: hasilnya bergantung pada
        // subclass Produk yang sebenarnya (Makanan, Minuman, atau ProdukLainnya).
        Label kategori = new Label(produk.getKategori() + " • " + produk.getKeterangan());
        kategori.getStyleClass().add("kartu-kategori");
        Label harga = new Label(FormatRupiah.format(produk.getHarga()));
        harga.getStyleClass().add("kartu-harga");

        Button tombolTambah = new Button("+ Tambah");
        tombolTambah.setMaxWidth(Double.MAX_VALUE);
        tombolTambah.setPrefHeight(34);
        tombolTambah.getStyleClass().addAll("tombol", "tombol-lembut");
        tombolTambah.setOnAction(event -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(100), tombolTambah);
            scale.setToX(0.92);
            scale.setToY(0.92);
            scale.setAutoReverse(true);
            scale.setCycleCount(2);
            scale.play();

            saatProdukDipilih.accept(produk);
        });

        kartu.getChildren().addAll(nama, kategori, harga, tombolTambah);
        return kartu;
    }
}
