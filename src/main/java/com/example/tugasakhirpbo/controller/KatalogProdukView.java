package com.example.tugasakhirpbo.controller;

import com.example.tugasakhirpbo.model.DapatDijual;
import com.example.tugasakhirpbo.model.Minuman;
import com.example.tugasakhirpbo.model.Produk;
import com.example.tugasakhirpbo.util.FormatRupiah;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Menampilkan produk yang dapat dijual sebagai kartu dalam grid dan memfilternya sesuai pencarian.
 *
 * <p>Kartu menyesuaikan fitur tiap subclass: kartu {@link Minuman} menyediakan pilihan ukuran
 * gelas (Reguler/Large), sedangkan kartu makanan menampilkan rincian pajak PB1 dan kemasan.</p>
 */
final class KatalogProdukView {
    private final TextField txtCari;
    private final GridPane gridProduk;
    private final Consumer<DapatDijual> saatProdukDipilih;
    private List<Produk> produk = List.of();
    private boolean takeAway;

    KatalogProdukView(TextField txtCari, GridPane gridProduk, Consumer<DapatDijual> saatProdukDipilih) {
        this.txtCari = txtCari;
        this.gridProduk = gridProduk;
        this.saatProdukDipilih = saatProdukDipilih;
        txtCari.textProperty().addListener((observable, lama, baru) -> tampilkanProduk());
    }

    void setProduk(List<Produk> produk) {
        this.produk = List.copyOf(produk);
        tampilkanProduk();
    }

    /** Memperbarui tampilan harga dan keterangan kartu saat mode Take Away berubah. */
    void setTakeAway(boolean takeAway) {
        this.takeAway = takeAway;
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
        VBox kartu = new VBox(8);
        kartu.setAlignment(Pos.CENTER);
        kartu.setPrefWidth(190);
        kartu.getStyleClass().add("kartu-produk");

        Label nama = new Label(produk.getNama());
        nama.getStyleClass().add("kartu-nama");

        Label kategori = new Label(produk.getKategori() + " • " + produk.getRincianHarga(takeAway));
        kategori.getStyleClass().add("kartu-kategori");

        Label harga = new Label(FormatRupiah.format(produk.hitungHargaJual(takeAway)));
        harga.getStyleClass().add("kartu-harga");

        Node opsiKhusus;
        ComboBox<Minuman.Ukuran> cmbUkuran = null;
        if (produk instanceof Minuman minuman) {
            // Hanya Minuman yang punya atribut pilihan ukuran gelas.
            cmbUkuran = new ComboBox<>();
            cmbUkuran.getItems().setAll(Minuman.Ukuran.values());
            cmbUkuran.getSelectionModel().select(minuman.getUkuran());
            cmbUkuran.setMaxWidth(Double.MAX_VALUE);
            cmbUkuran.setPrefHeight(30);
            cmbUkuran.getStyleClass().add("pilihan-ukuran");
            ComboBox<Minuman.Ukuran> selector = cmbUkuran;
            selector.valueProperty().addListener((obs, lama, baru) -> {
                Minuman varian = minuman.denganUkuran(baru);
                kategori.setText(varian.getKategori() + " • " + varian.getRincianHarga(takeAway));
                harga.setText(FormatRupiah.format(varian.hitungHargaJual(takeAway)));
            });
            opsiKhusus = cmbUkuran;
        } else {
            // Makanan menampilkan harga dasar sebelum PB1 / kemasan.
            Label infoDasar = new Label("Dasar " + FormatRupiah.format(produk.getHargaDasar()));
            infoDasar.setPrefHeight(30);
            infoDasar.setAlignment(Pos.CENTER);
            infoDasar.getStyleClass().add("kartu-info-dasar");
            opsiKhusus = infoDasar;
        }

        ComboBox<Minuman.Ukuran> pilihanUkuran = cmbUkuran;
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

            DapatDijual itemDipilih = (produk instanceof Minuman minuman && pilihanUkuran != null)
                    ? minuman.denganUkuran(pilihanUkuran.getValue())
                    : produk;
            saatProdukDipilih.accept(itemDipilih);
        });

        kartu.getChildren().addAll(nama, kategori, harga, opsiKhusus, tombolTambah);
        return kartu;
    }
}
