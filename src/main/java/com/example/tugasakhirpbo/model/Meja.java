package com.example.tugasakhirpbo.model;

/**
 * Representasi fasilitas meja makan di kafe/restoran.
 *
 * <p>{@code Meja} sengaja <strong>tidak</strong> mengimplementasikan {@link DapatDijual} dan
 * tidak mewarisi {@link Produk}. Karena bukan barang dagangan, {@code Meja} tidak bisa
 * dimasukkan ke {@code KeranjangBelanja}; perannya adalah menentukan lokasi pesanan dine-in
 * serta melacak apakah meja sedang ditempati atau tersedia.</p>
 */
public class Meja {
    private final int nomor;
    private final int kapasitas;
    private boolean terisi;

    public Meja(int nomor, int kapasitas) {
        if (nomor <= 0 || kapasitas <= 0) {
            throw new IllegalArgumentException("Nomor dan kapasitas meja harus lebih dari nol.");
        }
        this.nomor = nomor;
        this.kapasitas = kapasitas;
    }

    public int getNomor() {
        return nomor;
    }

    public int getKapasitas() {
        return kapasitas;
    }

    public boolean isTerisi() {
        return terisi;
    }

    /** Menandai meja sedang ditempati pelanggan. */
    public void tempati() {
        this.terisi = true;
    }

    /** Menandai meja sudah kosong dan siap dipakai pelanggan berikutnya. */
    public void kosongkan() {
        this.terisi = false;
    }

    /** Nama singkat meja yang disimpan pada riwayat transaksi, misalnya "Meja 1". */
    public String getNama() {
        return "Meja " + nomor;
    }

    @Override
    public String toString() {
        String status = terisi ? "Terisi" : "Tersedia";
        return getNama() + " (" + kapasitas + " kursi) • " + status;
    }
}
