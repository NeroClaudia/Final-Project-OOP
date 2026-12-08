package com.example.tugasakhirpbo.controller;

import com.example.tugasakhirpbo.database.KasirDatabase;
import com.example.tugasakhirpbo.model.ItemKeranjang;
import com.example.tugasakhirpbo.model.Produk;
import com.example.tugasakhirpbo.util.FormatRupiah;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainController {
    @FXML
    private TextField txtCari;
    @FXML
    private TextField txtBayar;
    @FXML
    private GridPane gridProduk;
    @FXML
    private TableView<ItemKeranjang> tableKeranjang;
    @FXML
    private TableColumn<ItemKeranjang, String> kolomProduk;
    @FXML
    private TableColumn<ItemKeranjang, Integer> kolomJumlah;
    @FXML
    private TableColumn<ItemKeranjang, String> kolomSubtotal;
    @FXML
    private Label lblSubtotal;
    @FXML
    private Label lblTotal;
    @FXML
    private Label lblKembalian;

    private final KasirDatabase database = new KasirDatabase();
    private final List<Produk> daftarProduk = new ArrayList<>();
    private final List<ItemKeranjang> keranjang = new ArrayList<>();
    private BigDecimal total = BigDecimal.ZERO;
    private Stage jendelaRiwayat;
    private RiwayatController riwayatController;

    @FXML
    private void initialize() {
        kolomProduk.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getProduk().getNama()));
        kolomJumlah.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getJumlah()));
        kolomSubtotal.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(formatUang(data.getValue().getSubtotal())));
        txtCari.textProperty().addListener((observable, lama, baru) -> tampilkanProduk(baru));
        txtBayar.textProperty().addListener((observable, lama, baru) -> perbaruiKembalian());

        try {
            database.siapkanDatabase();
            daftarProduk.addAll(database.ambilProduk());
            tampilkanProduk("");
        } catch (SQLException exception) {
            tampilkanPesan(Alert.AlertType.ERROR, "Koneksi database gagal",
                    exception.getMessage() == null ? "Tidak dapat menghubungi PostgreSQL." : exception.getMessage());
            Platform.exit();
        }
    }

    @FXML
    private void prosesPembayaran() {
        if (keranjang.isEmpty()) {
            tampilkanPesan(Alert.AlertType.WARNING, "Keranjang kosong", "Tambahkan produk sebelum membayar.");
            return;
        }

        BigDecimal pembayaran;
        try {
            pembayaran = new BigDecimal(txtBayar.getText().trim().replace(",", "."));
        } catch (NumberFormatException exception) {
            tampilkanPesan(Alert.AlertType.WARNING, "Pembayaran tidak valid",
                    "Masukkan nominal pembayaran, contoh: 50000.");
            return;
        }

        if (pembayaran.compareTo(total) < 0) {
            tampilkanPesan(Alert.AlertType.WARNING, "Pembayaran kurang",
                    "Nominal pembayaran harus sama dengan atau lebih besar dari total.");
            return;
        }

        try {
            long idTransaksi = database.simpanTransaksi(keranjang, total, pembayaran);
            BigDecimal kembalian = pembayaran.subtract(total);
            tampilkanPesan(Alert.AlertType.INFORMATION, "Pembayaran berhasil",
                    "Transaksi #" + idTransaksi + " tersimpan.\nKembalian: " + formatUang(kembalian));
            kosongkanKeranjang();
            if (jendelaRiwayat != null && jendelaRiwayat.isShowing()) {
                riwayatController.muatRiwayat();
            }
        } catch (SQLException exception) {
            tampilkanPesan(Alert.AlertType.ERROR, "Transaksi gagal disimpan",
                    exception.getMessage() == null ? "Terjadi kesalahan saat menyimpan transaksi." : exception.getMessage());
        }
    }

    @FXML
    private void batalkanTransaksi() {
        kosongkanKeranjang();
    }

    @FXML
    private void kurangiItem() {
        ItemKeranjang item = tableKeranjang.getSelectionModel().getSelectedItem();
        if (item == null) {
            tampilkanPesan(Alert.AlertType.WARNING, "Belum ada produk dipilih",
                    "Klik salah satu produk di keranjang, lalu tekan Kurangi.");
            return;
        }

        item.kurangiJumlah();
        if (item.isKosong()) {
            keranjang.remove(item);
        }
        perbaruiKeranjang();

        if (keranjang.contains(item)) {
            tableKeranjang.getSelectionModel().select(item);
        }
    }

    @FXML
    private void bukaRiwayat() {
        if (jendelaRiwayat != null && jendelaRiwayat.isShowing()) {
            riwayatController.muatRiwayat();
            jendelaRiwayat.toFront();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/tugasakhirpbo/riwayat-view.fxml"));
            Scene scene = new Scene(loader.load());
            riwayatController = loader.getController();

            jendelaRiwayat = new Stage();
            jendelaRiwayat.setTitle("Riwayat Transaksi");
            jendelaRiwayat.initOwner(tableKeranjang.getScene().getWindow());
            jendelaRiwayat.setScene(scene);
            jendelaRiwayat.setMinWidth(1050);
            jendelaRiwayat.setMinHeight(550);
            jendelaRiwayat.show();
        } catch (IOException exception) {
            tampilkanPesan(Alert.AlertType.ERROR, "Riwayat gagal dibuka",
                    exception.getMessage() == null ? "Halaman riwayat tidak dapat dimuat." : exception.getMessage());
        }
    }

    private void tampilkanProduk(String kataKunci) {
        gridProduk.getChildren().clear();
        String filter = kataKunci == null ? "" : kataKunci.trim().toLowerCase(Locale.ROOT);

        int index = 0;
        for (Produk produk : daftarProduk) {
            if (!produk.getNama().toLowerCase(Locale.ROOT).contains(filter)) {
                continue;
            }

            VBox kartu = new VBox(10);
            kartu.setAlignment(Pos.CENTER);
            kartu.setPrefWidth(190);
            kartu.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-padding: 18;");

            Label nama = new Label(produk.getNama());
            nama.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #334155;");
            Label kategori = new Label(produk.getKategori());
            kategori.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
            Label harga = new Label(formatUang(produk.getHarga()));
            harga.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2563EB;");

            Button tombolTambah = new Button("+ Tambah");
            tombolTambah.setMaxWidth(Double.MAX_VALUE);
            tombolTambah.setStyle("-fx-background-color: #EFF6FF; -fx-text-fill: #2563EB; -fx-background-radius: 7;");
            tombolTambah.setOnAction(event -> tambahKeKeranjang(produk));

            kartu.getChildren().addAll(nama, kategori, harga, tombolTambah);
            gridProduk.add(kartu, index % 3, index / 3);
            index++;
        }
    }

    private void tambahKeKeranjang(Produk produk) {
        ItemKeranjang item = keranjang.stream()
                .filter(baris -> baris.getProduk().getId() == produk.getId())
                .findFirst()
                .orElse(null);
        if (item == null) {
            keranjang.add(new ItemKeranjang(produk));
        } else {
            item.tambahJumlah();
        }
        perbaruiKeranjang();
    }

    private void perbaruiKeranjang() {
        tableKeranjang.getItems().setAll(keranjang);
        tableKeranjang.refresh();
        total = keranjang.stream()
                .map(ItemKeranjang::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        lblSubtotal.setText(formatUang(total));
        lblTotal.setText(formatUang(total));

        perbaruiKembalian();
    }

    private void perbaruiKembalian() {
        try {
            BigDecimal pembayaran = new BigDecimal(txtBayar.getText().trim().replace(",", "."));
            lblKembalian.setText(formatUang(pembayaran.subtract(total).max(BigDecimal.ZERO)));
        } catch (NumberFormatException exception) {
            lblKembalian.setText(formatUang(BigDecimal.ZERO));
        }
    }

    private void kosongkanKeranjang() {
        keranjang.clear();
        txtBayar.clear();
        lblKembalian.setText(formatUang(BigDecimal.ZERO));
        perbaruiKeranjang();
    }

    private String formatUang(BigDecimal nominal) {
        return FormatRupiah.format(nominal);
    }

    private void tampilkanPesan(Alert.AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}
