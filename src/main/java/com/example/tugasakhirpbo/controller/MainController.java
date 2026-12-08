package com.example.tugasakhirpbo.controller;

import com.example.tugasakhirpbo.database.KasirDatabase;
import com.example.tugasakhirpbo.model.ItemKeranjang;
import com.example.tugasakhirpbo.model.Produk;
import com.example.tugasakhirpbo.util.FormatRupiah;
import com.example.tugasakhirpbo.util.GayaDialog;

import javafx.animation.PauseTransition;
import javafx.beans.InvalidationListener;
import javafx.beans.WeakInvalidationListener;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.css.PseudoClass;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.animation.ScaleTransition;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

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

    private static final PseudoClass BARIS_BARU = PseudoClass.getPseudoClass("baru");
    private final PauseTransition jedaSorot = new PauseTransition(Duration.millis(600));
    private final ObjectProperty<ItemKeranjang> itemDisorot = new SimpleObjectProperty<>();

    @FXML
    private void initialize() {
        kolomProduk.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getProduk().getNama()));
        kolomJumlah.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getJumlah()));
        kolomSubtotal.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(formatUang(data.getValue().getSubtotal())));
        tableKeranjang.setRowFactory(tabel -> {
            TableRow<ItemKeranjang> baris = new TableRow<>();
            InvalidationListener perbaruiSorot = observable -> baris.pseudoClassStateChanged(BARIS_BARU,
                    baris.getItem() != null && baris.getItem() == itemDisorot.get());
            baris.itemProperty().addListener(perbaruiSorot);
            // Listener lemah supaya baris lama yang sudah dibuang tidak tertahan di memori.
            itemDisorot.addListener(new WeakInvalidationListener(perbaruiSorot));
            baris.getProperties().put("perbaruiSorot", perbaruiSorot);
            return baris;
        });
        jedaSorot.setOnFinished(event -> itemDisorot.set(null));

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
        if (keranjang.isEmpty()) {
            return;
        }

        ButtonType tombolBatalkan = new ButtonType("Ya, batalkan", ButtonBar.ButtonData.OK_DONE);
        ButtonType tombolKembali = new ButtonType("Kembali", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION,
                "Semua produk di keranjang akan dihapus.", tombolBatalkan, tombolKembali);
        konfirmasi.setTitle("Batalkan transaksi");
        konfirmasi.setHeaderText("Batalkan transaksi ini?");
        GayaDialog.terapkan(konfirmasi);
        // Enter memilih "Kembali" supaya keranjang tidak terhapus tanpa sengaja.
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
            sorotBaris(item);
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
            kartu.getStyleClass().add("kartu-produk");
            // Kartu tidak merespons klik agar produk hanya bertambah lewat tombol "+ Tambah".

            Label nama = new Label(produk.getNama());
            nama.getStyleClass().add("kartu-nama");
            Label kategori = new Label(produk.getKategori());
            kategori.getStyleClass().add("kartu-kategori");
            Label harga = new Label(formatUang(produk.getHarga()));
            harga.getStyleClass().add("kartu-harga");

            Button tombolTambah = new Button("+ Tambah");
            tombolTambah.setMaxWidth(Double.MAX_VALUE);
            tombolTambah.setPrefHeight(34);
            tombolTambah.getStyleClass().addAll("tombol", "tombol-lembut");

            // Animasi efek tekan khusus untuk tombol tambah
            tombolTambah.setOnAction(event -> {
                ScaleTransition scale = new ScaleTransition(Duration.millis(100), tombolTambah);
                scale.setToX(0.92);
                scale.setToY(0.92);
                scale.setAutoReverse(true);
                scale.setCycleCount(2);
                scale.play();

                tambahKeKeranjang(produk);
            });

            kartu.getChildren().addAll(nama, kategori, harga, tombolTambah);
            gridProduk.add(kartu, index % 3, index / 3);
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

    private void tambahKeKeranjang(Produk produk) {
        ItemKeranjang item = keranjang.stream()
                .filter(baris -> baris.getProduk().getId() == produk.getId())
                .findFirst()
                .orElse(null);
        if (item == null) {
            item = new ItemKeranjang(produk);
            keranjang.add(item);
        } else {
            item.tambahJumlah();
        }
        perbaruiKeranjang();
        tableKeranjang.getSelectionModel().select(item);
        tableKeranjang.scrollTo(item);
        sorotBaris(item);
    }

    private void sorotBaris(ItemKeranjang item) {
        itemDisorot.set(null);
        itemDisorot.set(item);
        jedaSorot.playFromStart();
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
        GayaDialog.terapkan(alert);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}
