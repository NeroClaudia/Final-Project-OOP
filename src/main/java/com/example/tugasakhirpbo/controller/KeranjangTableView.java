package com.example.tugasakhirpbo.controller;

import com.example.tugasakhirpbo.model.ItemKeranjang;
import com.example.tugasakhirpbo.util.FormatRupiah;
import javafx.animation.PauseTransition;
import javafx.beans.InvalidationListener;
import javafx.beans.WeakInvalidationListener;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.css.PseudoClass;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.util.Duration;

import java.math.BigDecimal;
import java.util.List;

final class KeranjangTableView {
    private static final PseudoClass BARIS_BARU = PseudoClass.getPseudoClass("baru");

    private final TableView<ItemKeranjang> table;
    private final Label lblSubtotal;
    private final Label lblTotal;
    private final PauseTransition jedaSorot = new PauseTransition(Duration.millis(600));
    private final ObjectProperty<ItemKeranjang> itemDisorot = new SimpleObjectProperty<>();

    KeranjangTableView(
            TableView<ItemKeranjang> table,
            TableColumn<ItemKeranjang, String> kolomProduk,
            TableColumn<ItemKeranjang, Integer> kolomJumlah,
            TableColumn<ItemKeranjang, String> kolomSubtotal,
            Label lblSubtotal,
            Label lblTotal) {
        this.table = table;
        this.lblSubtotal = lblSubtotal;
        this.lblTotal = lblTotal;

        kolomProduk.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getProduk().getNama()));
        kolomJumlah.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getJumlah()));
        kolomSubtotal.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(FormatRupiah.format(data.getValue().getSubtotal())));
        table.setRowFactory(tabel -> {
            TableRow<ItemKeranjang> baris = new TableRow<>();
            InvalidationListener perbaruiSorot = observable -> baris.pseudoClassStateChanged(BARIS_BARU,
                    baris.getItem() != null && baris.getItem() == itemDisorot.get());
            baris.itemProperty().addListener(perbaruiSorot);
            // Listener lemah mencegah baris lama tertahan di memori.
            itemDisorot.addListener(new WeakInvalidationListener(perbaruiSorot));
            baris.getProperties().put("perbaruiSorot", perbaruiSorot);
            return baris;
        });
        jedaSorot.setOnFinished(event -> itemDisorot.set(null));
    }

    ItemKeranjang getItemTerpilih() {
        return table.getSelectionModel().getSelectedItem();
    }

    void tampilkan(List<ItemKeranjang> item, BigDecimal total) {
        table.getItems().setAll(item);
        table.refresh();
        lblSubtotal.setText(FormatRupiah.format(total));
        lblTotal.setText(FormatRupiah.format(total));
    }

    void pilihDanSorot(ItemKeranjang item) {
        table.getSelectionModel().select(item);
        table.scrollTo(item);
        sorot(item);
    }

    void sorot(ItemKeranjang item) {
        itemDisorot.set(null);
        itemDisorot.set(item);
        jedaSorot.playFromStart();
    }

}
