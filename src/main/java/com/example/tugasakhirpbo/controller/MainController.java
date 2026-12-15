package com.example.tugasakhirpbo.controller;

import com.example.tugasakhirpbo.database.KasirDatabase;
import com.example.tugasakhirpbo.model.DapatDijual;
import com.example.tugasakhirpbo.model.ItemKeranjang;
import com.example.tugasakhirpbo.model.Meja;
import com.example.tugasakhirpbo.pembayaran.MetodePembayaran;
import com.example.tugasakhirpbo.pembayaran.PembayaranDitolakException;
import com.example.tugasakhirpbo.pembayaran.PembayaranKartuDebit;
import com.example.tugasakhirpbo.pembayaran.PembayaranQris;
import com.example.tugasakhirpbo.pembayaran.PembayaranTunai;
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
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

/**
 * Controller jendela kasir utama.
 *
 * <p>Mengoordinasikan katalog produk ({@link DapatDijual}), pilihan fasilitas {@link Meja}
 * yang tidak bisa masuk keranjang, keranjang belanja, metode pembayaran polimorfik
 * ({@link MetodePembayaran}), serta penyimpanan transaksi.</p>
 */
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
    private ComboBox<Meja> cmbMeja;
    @FXML
    private CheckBox chkTakeAway;
    @FXML
    private Button btnKosongkanMeja;
    @FXML
    private ComboBox<MetodePembayaran> cmbMetode;
    @FXML
    private Label lblSubtotal;
    @FXML
    private Label lblBiayaAdmin;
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
        keranjangTableView = new KeranjangTableView(tableKeranjang, kolomProduk, kolomJumlah, kolomSubtotal);
        siapkanMeja();
        siapkanMetodePembayaran();
        txtBayar.textProperty().addListener((observable, lama, baru) -> perbaruiRingkasan());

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

    /**
     * Menyiapkan daftar fasilitas meja kafe. Objek {@link Meja} bukan {@link DapatDijual}
     * sehingga hanya dipilih sebagai lokasi layanan, tidak pernah masuk ke keranjang.
     */
    private void siapkanMeja() {
        cmbMeja.getItems().setAll(
                new Meja(1, 2),
                new Meja(2, 2),
                new Meja(3, 4),
                new Meja(4, 4),
                new Meja(5, 6));
        cmbMeja.setButtonCell(buatSelMeja());
        cmbMeja.setCellFactory(list -> buatSelMeja());
        cmbMeja.getSelectionModel().selectFirst();
        cmbMeja.valueProperty().addListener((obs, lama, baru) -> perbaruiStatusMeja());
        chkTakeAway.selectedProperty().addListener((obs, lama, baru) -> saatModeLayananBerubah(baru));
        perbaruiStatusMeja();
    }

    private ListCell<Meja> buatSelMeja() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Meja meja, boolean empty) {
                super.updateItem(meja, empty);
                setText(empty || meja == null ? null : meja.toString());
            }
        };
    }

    /** Mengubah mode layanan antara makan di meja dan Take Away (+biaya kemasan khusus makanan). */
    private void saatModeLayananBerubah(boolean takeAway) {
        keranjang.setTakeAway(takeAway);
        katalogProdukView.setTakeAway(takeAway);
        cmbMeja.setDisable(takeAway);
        perbaruiStatusMeja();
        perbaruiKeranjang();
    }

    private void perbaruiStatusMeja() {
        Meja meja = cmbMeja.getValue();
        btnKosongkanMeja.setDisable(chkTakeAway.isSelected() || meja == null || !meja.isTerisi());
    }

    private void segarkanTampilanMeja() {
        Meja terpilih = cmbMeja.getValue();
        cmbMeja.setButtonCell(buatSelMeja());
        int index = cmbMeja.getItems().indexOf(terpilih);
        if (index >= 0) {
            cmbMeja.getItems().set(index, terpilih);
            cmbMeja.getSelectionModel().select(index);
        }
        perbaruiStatusMeja();
    }

    @FXML
    private void kosongkanMeja() {
        Meja meja = cmbMeja.getValue();
        if (meja != null && meja.isTerisi()) {
            meja.kosongkan();
            segarkanTampilanMeja();
        }
    }

    /**
     * Mengisi ComboBox dengan objek-objek berbeda yang sama-sama bertipe MetodePembayaran.
     * Menambah metode baru cukup dengan menambahkan objeknya ke daftar ini.
     */
    private void siapkanMetodePembayaran() {
        cmbMetode.getItems().setAll(
                new PembayaranTunai(),
                new PembayaranQris(),
                new PembayaranKartuDebit());
        cmbMetode.getSelectionModel().selectFirst();
        cmbMetode.valueProperty().addListener((observable, lama, baru) -> sesuaikanInputPembayaran());
        sesuaikanInputPembayaran();
    }

    /** Mengaktifkan kolom nominal hanya untuk metode yang membutuhkannya (tunai). */
    private void sesuaikanInputPembayaran() {
        MetodePembayaran metode = cmbMetode.getValue();
        boolean butuhNominal = metode.butuhInputNominal();
        txtBayar.setDisable(!butuhNominal);
        if (butuhNominal) {
            txtBayar.setPromptText("Contoh: 50000");
        } else {
            txtBayar.clear();
            txtBayar.setPromptText("Otomatis pas tagihan");
        }
        perbaruiRingkasan();
    }

    @FXML
    private void prosesPembayaran() {
        if (keranjang.isKosong()) {
            tampilkanPesan(Alert.AlertType.WARNING, "Keranjang kosong", "Tambahkan produk sebelum membayar.");
            return;
        }

        boolean takeAway = chkTakeAway.isSelected();
        Meja mejaTerpilih = cmbMeja.getValue();
        String lokasi = takeAway || mejaTerpilih == null ? "Take Away" : mejaTerpilih.getNama();

        MetodePembayaran metode = cmbMetode.getValue();
        BigDecimal subtotal = keranjang.getTotal();
        BigDecimal biayaAdmin = metode.hitungBiayaAdmin(subtotal);
        BigDecimal totalTagihan = metode.hitungTotalTagihan(subtotal);

        BigDecimal nominalInput = null;
        if (metode.butuhInputNominal()) {
            try {
                nominalInput = FormatRupiah.parse(txtBayar.getText());
            } catch (NumberFormatException exception) {
                tampilkanPesan(Alert.AlertType.WARNING, "Pembayaran tidak valid",
                        "Masukkan nominal pembayaran, contoh: 50000 atau 50.000.");
                return;
            }
        }

        BigDecimal jumlahDibayar;
        try {
            // Pemanggilan polimorfik: aturan validasi berbeda untuk tunai dan digital.
            jumlahDibayar = metode.prosesPembayaran(totalTagihan, nominalInput);
        } catch (PembayaranDitolakException exception) {
            tampilkanPesan(Alert.AlertType.WARNING, "Pembayaran ditolak", exception.getMessage());
            return;
        }

        try {
            long idTransaksi = database.simpanTransaksi(
                    keranjang.getItem(), lokasi, takeAway,
                    metode.getNama(), biayaAdmin, totalTagihan, jumlahDibayar);
            if (!takeAway && mejaTerpilih != null) {
                mejaTerpilih.tempati();
                segarkanTampilanMeja();
            }
            BigDecimal kembalian = metode.hitungKembalian(totalTagihan, jumlahDibayar);
            tampilkanPesan(Alert.AlertType.INFORMATION, "Pembayaran berhasil",
                    "Transaksi #" + idTransaksi + " tersimpan.\n"
                            + "Lokasi: " + lokasi + "\n"
                            + "Metode: " + metode.getNama() + "\n"
                            + "Total: " + FormatRupiah.format(totalTagihan) + "\n"
                            + "Kembalian: " + FormatRupiah.format(kembalian));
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

    private void tambahKeKeranjang(DapatDijual produk) {
        ItemKeranjang item = keranjang.tambah(produk);
        perbaruiKeranjang();
        keranjangTableView.pilihDanSorot(item);
    }

    private void perbaruiKeranjang() {
        keranjangTableView.tampilkan(keranjang.getItem(), keranjang.isTakeAway());
        perbaruiRingkasan();
    }

    /** Menghitung ulang subtotal, biaya admin, total, dan kembalian sesuai metode terpilih. */
    private void perbaruiRingkasan() {
        MetodePembayaran metode = cmbMetode.getValue();
        BigDecimal subtotal = keranjang.getTotal();
        BigDecimal totalTagihan = metode.hitungTotalTagihan(subtotal);

        lblSubtotal.setText(FormatRupiah.format(subtotal));
        lblBiayaAdmin.setText(FormatRupiah.format(metode.hitungBiayaAdmin(subtotal)));
        lblTotal.setText(FormatRupiah.format(totalTagihan));

        BigDecimal kembalian = BigDecimal.ZERO;
        if (metode.butuhInputNominal()) {
            try {
                kembalian = metode.hitungKembalian(totalTagihan, FormatRupiah.parse(txtBayar.getText()));
            } catch (NumberFormatException exception) {
                // Nominal belum lengkap atau tidak valid: kembalian tetap Rp0.
            }
        }
        lblKembalian.setText(FormatRupiah.format(kembalian));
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
