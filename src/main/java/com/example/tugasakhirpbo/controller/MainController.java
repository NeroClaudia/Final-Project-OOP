package com.example.tugasakhirpbo.controller;

import com.example.tugasakhirpbo.database.KasirDatabase;
import com.example.tugasakhirpbo.model.ItemKeranjang;
import com.example.tugasakhirpbo.model.Produk;
import com.example.tugasakhirpbo.service.KeranjangBelanja;
import com.example.tugasakhirpbo.util.FormatRupiah;
import com.example.tugasakhirpbo.util.GayaDialog;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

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
    private final KeranjangBelanja keranjang = new KeranjangBelanja();
    private KatalogProdukView katalogProdukView;
    private KeranjangTableView keranjangTableView;
    private Stage jendelaRiwayat;
    private RiwayatController riwayatController;

    @FXML
    private void initialize() {
        katalogProdukView = new KatalogProdukView(txtCari, gridProduk, this::tambahKeKeranjang);
        keranjangTableView = new KeranjangTableView(
                tableKeranjang, kolomProduk, kolomJumlah, kolomSubtotal, lblSubtotal, lblTotal);
        txtBayar.textProperty().addListener((observable, lama, baru) -> perbaruiKembalian());

        try {
            database.siapkanDatabase();
            katalogProdukView.setProduk(database.ambilProduk());
            perbaruiKeranjang();
        } catch (SQLException exception) {
            tampilkanPesan(Alert.AlertType.ERROR, "Koneksi database gagal",
                    exception.getMessage() == null ? "Tidak dapat menghubungi PostgreSQL." : exception.getMessage());
            Platform.exit();
        }
    }

    @FXML
    private void prosesPembayaran() {
        if (keranjang.isKosong()) {
            tampilkanPesan(Alert.AlertType.WARNING, "Keranjang kosong", "Tambahkan produk sebelum membayar.");
            return;
        }

        BigDecimal pembayaran;
        try {
            pembayaran = parseNominal(txtBayar.getText());
        } catch (NumberFormatException exception) {
            tampilkanPesan(Alert.AlertType.WARNING, "Pembayaran tidak valid",
                    "Masukkan nominal pembayaran, contoh: 50000.");
            return;
        }

        BigDecimal total = keranjang.getTotal();
        if (pembayaran.compareTo(total) < 0) {
            tampilkanPesan(Alert.AlertType.WARNING, "Pembayaran kurang",
                    "Nominal pembayaran harus sama dengan atau lebih besar dari total.");
            return;
        }

        try {
            long idTransaksi = database.simpanTransaksi(keranjang.getItem(), total, pembayaran);
            BigDecimal kembalian = pembayaran.subtract(total);
            tampilkanPesan(Alert.AlertType.INFORMATION, "Pembayaran berhasil",
                    "Transaksi #" + idTransaksi + " tersimpan.\nKembalian: " + FormatRupiah.format(kembalian));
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
        if (keranjang.isKosong()) {
            return;
        }

        ButtonType tombolBatalkan = new ButtonType("Ya, batalkan", ButtonBar.ButtonData.OK_DONE);
        ButtonType tombolKembali = new ButtonType("Kembali", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION,
                "Semua produk di keranjang akan dihapus.", tombolBatalkan, tombolKembali);
        konfirmasi.setTitle("Batalkan transaksi");
        konfirmasi.setHeaderText("Batalkan transaksi ini?");
        GayaDialog.terapkan(konfirmasi);
        // Enter memilih "Kembali" agar keranjang tidak terhapus tanpa sengaja.
        Button tombolYa = (Button) konfirmasi.getDialogPane().lookupButton(tombolBatalkan);
        tombolYa.setDefaultButton(false);
        tombolYa.getStyleClass().add("tombol-bahaya");
        ((Button) konfirmasi.getDialogPane().lookupButton(tombolKembali)).setDefaultButton(true);

        if (konfirmasi.showAndWait().orElse(tombolKembali) == tombolBatalkan) {
            kosongkanKeranjang();
        }
    }

    @FXML
    private void kurangiItem() {
        ItemKeranjang item = keranjangTableView.getItemTerpilih();
        if (item == null) {
            tampilkanPesan(Alert.AlertType.WARNING, "Belum ada produk dipilih",
                    "Klik salah satu produk di keranjang, lalu tekan Kurangi.");
            return;
        }

        boolean masihAda = keranjang.kurangi(item);
        perbaruiKeranjang();
        if (masihAda) {
            keranjangTableView.pilihDanSorot(item);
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

    private void tambahKeKeranjang(Produk produk) {
        ItemKeranjang item = keranjang.tambah(produk);
        perbaruiKeranjang();
        keranjangTableView.pilihDanSorot(item);
    }

    private void perbaruiKeranjang() {
        keranjangTableView.tampilkan(keranjang.getItem(), keranjang.getTotal());
        perbaruiKembalian();
    }

    private void perbaruiKembalian() {
        try {
            BigDecimal pembayaran = parseNominal(txtBayar.getText());
            lblKembalian.setText(FormatRupiah.format(
                    pembayaran.subtract(keranjang.getTotal()).max(BigDecimal.ZERO)));
        } catch (NumberFormatException exception) {
            lblKembalian.setText(FormatRupiah.format(BigDecimal.ZERO));
        }
    }

    private BigDecimal parseNominal(String nominal) {
        return new BigDecimal(nominal.trim().replace(",", "."));
    }

    private void kosongkanKeranjang() {
        keranjang.kosongkan();
        txtBayar.clear();
        perbaruiKeranjang();
    }

    private void tampilkanPesan(Alert.AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        GayaDialog.terapkan(alert);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}
