package com.example.tugasakhirpbo.controller;

import com.example.tugasakhirpbo.database.KasirDatabase;
import com.example.tugasakhirpbo.model.DetailTransaksi;
import com.example.tugasakhirpbo.model.Transaksi;
import com.example.tugasakhirpbo.util.FormatRupiah;
import com.example.tugasakhirpbo.util.GayaDialog;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;

/** Controller jendela riwayat: daftar transaksi dan detail barang dari transaksi terpilih. */
public class RiwayatController {
    @FXML
    private TableView<Transaksi> tableTransaksi;
    @FXML
    private TableColumn<Transaksi, Long> kolomNomor;
    @FXML
    private TableColumn<Transaksi, String> kolomWaktu;
    @FXML
    private TableColumn<Transaksi, String> kolomLokasi;
    @FXML
    private TableColumn<Transaksi, String> kolomMetode;
    @FXML
    private TableColumn<Transaksi, String> kolomTotal;
    @FXML
    private TableColumn<Transaksi, String> kolomBayar;
    @FXML
    private TableColumn<Transaksi, String> kolomKembalian;
    @FXML
    private Label lblJudulDetail;
    @FXML
    private Label lblInfoDetail;
    @FXML
    private TableView<DetailTransaksi> tableDetail;
    @FXML
    private TableColumn<DetailTransaksi, String> kolomDetailProduk;
    @FXML
    private TableColumn<DetailTransaksi, String> kolomDetailHarga;
    @FXML
    private TableColumn<DetailTransaksi, Integer> kolomDetailJumlah;
    @FXML
    private TableColumn<DetailTransaksi, String> kolomDetailSubtotal;

    private final KasirDatabase database = new KasirDatabase();
    private final DateTimeFormatter formatWaktu = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    private void initialize() {
        kolomNomor.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getId()));
        kolomWaktu.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getWaktu().format(formatWaktu)));
        kolomLokasi.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getLokasi()));
        kolomMetode.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getMetodePembayaran()));
        kolomTotal.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(FormatRupiah.format(data.getValue().getTotal())));
        kolomBayar.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(FormatRupiah.format(data.getValue().getPembayaran())));
        kolomKembalian.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(FormatRupiah.format(data.getValue().getKembalian())));

        kolomDetailProduk.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getNamaProduk()));
        kolomDetailHarga.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(FormatRupiah.format(data.getValue().getHarga())));
        kolomDetailJumlah.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getJumlah()));
        kolomDetailSubtotal.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(FormatRupiah.format(data.getValue().getSubtotal())));

        tableTransaksi.getSelectionModel().selectedItemProperty()
                .addListener((observable, lama, baru) -> tampilkanDetail(baru));

        muatRiwayat();
    }

    public void muatRiwayat() {
        try {
            tableTransaksi.getItems().setAll(database.ambilRiwayatTransaksi());
            tampilkanDetail(null);
        } catch (SQLException exception) {
            tampilkanError("Riwayat gagal dimuat", exception);
        }
    }

    private void tampilkanDetail(Transaksi transaksi) {
        if (transaksi == null) {
            lblJudulDetail.setText("Detail Transaksi");
            lblInfoDetail.setText("Pilih transaksi di sebelah kiri.");
            tableDetail.getItems().clear();
            return;
        }

        try {
            lblJudulDetail.setText("Detail Transaksi #" + transaksi.getId());
            String info = transaksi.getLokasi() + " • " + transaksi.getMetodePembayaran();
            if (transaksi.getBiayaAdmin().signum() > 0) {
                info += " • Admin " + FormatRupiah.format(transaksi.getBiayaAdmin());
            }
            lblInfoDetail.setText(info);
            tableDetail.getItems().setAll(database.ambilDetailTransaksi(transaksi.getId()));
        } catch (SQLException exception) {
            tampilkanError("Detail transaksi gagal dimuat", exception);
        }
    }

    private void tampilkanError(String judul, SQLException exception) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        GayaDialog.terapkan(alert);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(exception.getMessage() == null
                ? "Tidak dapat mengambil data dari PostgreSQL." : exception.getMessage());
        alert.showAndWait();
    }
}
