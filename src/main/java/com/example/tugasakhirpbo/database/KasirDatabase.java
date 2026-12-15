package com.example.tugasakhirpbo.database;

import com.example.tugasakhirpbo.model.DetailTransaksi;
import com.example.tugasakhirpbo.model.ItemKeranjang;
import com.example.tugasakhirpbo.model.Produk;
import com.example.tugasakhirpbo.model.Transaksi;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Mengelola tabel PostgreSQL serta operasi baca/tulis produk dan transaksi.
 * Semua query memakai {@link PreparedStatement} agar aman dari SQL injection.
 */
public class KasirDatabase {
    /** Membuat tabel bila belum ada, lalu mengisi produk contoh. */
    public void siapkanDatabase() throws SQLException {
        try (Connection connection = KoneksiDatabase.bukaKoneksi();
             Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS produk (
                        id SERIAL PRIMARY KEY,
                        nama VARCHAR(100) NOT NULL UNIQUE,
                        kategori VARCHAR(50) NOT NULL,
                        harga NUMERIC(12, 2) NOT NULL CHECK (harga >= 0)
                    )
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS transaksi (
                        id BIGSERIAL PRIMARY KEY,
                        waktu TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        total NUMERIC(12, 2) NOT NULL,
                        pembayaran NUMERIC(12, 2) NOT NULL
                    )
                    """);
            // Kolom tambahan untuk metode pembayaran. ADD COLUMN IF NOT EXISTS membuat database
            // lama tetap kompatibel; transaksi lama otomatis dianggap dibayar tunai.
            statement.execute("""
                    ALTER TABLE transaksi
                        ADD COLUMN IF NOT EXISTS metode_pembayaran VARCHAR(30) NOT NULL DEFAULT 'Tunai',
                        ADD COLUMN IF NOT EXISTS biaya_admin NUMERIC(12, 2) NOT NULL DEFAULT 0
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS detail_transaksi (
                        id BIGSERIAL PRIMARY KEY,
                        transaksi_id BIGINT NOT NULL REFERENCES transaksi(id),
                        produk_id INTEGER NOT NULL REFERENCES produk(id),
                        nama_produk VARCHAR(100) NOT NULL,
                        harga NUMERIC(12, 2) NOT NULL,
                        jumlah INTEGER NOT NULL CHECK (jumlah > 0),
                        subtotal NUMERIC(12, 2) NOT NULL
                    )
                    """);
        }

        isiProdukContoh();
    }

    public List<Produk> ambilProduk() throws SQLException {
        List<Produk> produk = new ArrayList<>();
        String sql = "SELECT id, nama, kategori, harga FROM produk ORDER BY nama";

        try (Connection connection = KoneksiDatabase.bukaKoneksi();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                // Factory memilih subclass (Makanan/Minuman/ProdukLainnya) berdasarkan kategori.
                produk.add(Produk.buat(
                        result.getInt("id"),
                        result.getString("nama"),
                        result.getString("kategori"),
                        result.getBigDecimal("harga")
                ));
            }
        }
        return produk;
    }

    /**
     * Menyimpan transaksi beserta detail barangnya dalam satu transaksi database.
     *
     * @param item             daftar barang di keranjang
     * @param metodePembayaran nama metode pembayaran yang dipakai
     * @param biayaAdmin       biaya admin dari metode pembayaran
     * @param total            total tagihan (subtotal barang + biaya admin)
     * @param pembayaran       uang yang diterima dari pelanggan
     * @return id transaksi yang baru dibuat
     */
    public long simpanTransaksi(List<ItemKeranjang> item, String metodePembayaran, BigDecimal biayaAdmin,
                                BigDecimal total, BigDecimal pembayaran)
            throws SQLException {
        String transaksiSql = """
                INSERT INTO transaksi (metode_pembayaran, biaya_admin, total, pembayaran) VALUES (?, ?, ?, ?)
                """;
        String detailSql = """
                INSERT INTO detail_transaksi
                    (transaksi_id, produk_id, nama_produk, harga, jumlah, subtotal)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = KoneksiDatabase.bukaKoneksi()) {
            connection.setAutoCommit(false);
            try (PreparedStatement transaksi = connection.prepareStatement(
                    transaksiSql, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement detail = connection.prepareStatement(detailSql)) {
                transaksi.setString(1, metodePembayaran);
                transaksi.setBigDecimal(2, biayaAdmin);
                transaksi.setBigDecimal(3, total);
                transaksi.setBigDecimal(4, pembayaran);
                transaksi.executeUpdate();

                long transaksiId;
                try (ResultSet keys = transaksi.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("ID transaksi tidak berhasil dibuat.");
                    }
                    transaksiId = keys.getLong(1);
                }

                for (ItemKeranjang baris : item) {
                    detail.setLong(1, transaksiId);
                    detail.setInt(2, baris.getProduk().getId());
                    detail.setString(3, baris.getProduk().getNama());
                    detail.setBigDecimal(4, baris.getProduk().getHarga());
                    detail.setInt(5, baris.getJumlah());
                    detail.setBigDecimal(6, baris.getSubtotal());
                    detail.addBatch();
                }
                detail.executeBatch();
                connection.commit();
                return transaksiId;
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    public List<Transaksi> ambilRiwayatTransaksi() throws SQLException {
        List<Transaksi> riwayat = new ArrayList<>();
        String sql = """
                SELECT id, waktu, metode_pembayaran, biaya_admin, total, pembayaran
                FROM transaksi
                ORDER BY id DESC
                """;

        try (Connection connection = KoneksiDatabase.bukaKoneksi();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                riwayat.add(new Transaksi(
                        result.getLong("id"),
                        result.getTimestamp("waktu").toLocalDateTime(),
                        result.getString("metode_pembayaran"),
                        result.getBigDecimal("biaya_admin"),
                        result.getBigDecimal("total"),
                        result.getBigDecimal("pembayaran")
                ));
            }
        }
        return riwayat;
    }

    public List<DetailTransaksi> ambilDetailTransaksi(long idTransaksi) throws SQLException {
        List<DetailTransaksi> detail = new ArrayList<>();
        String sql = """
                SELECT nama_produk, harga, jumlah, subtotal
                FROM detail_transaksi
                WHERE transaksi_id = ?
                ORDER BY id
                """;

        try (Connection connection = KoneksiDatabase.bukaKoneksi();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, idTransaksi);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    detail.add(new DetailTransaksi(
                            result.getString("nama_produk"),
                            result.getBigDecimal("harga"),
                            result.getInt("jumlah"),
                            result.getBigDecimal("subtotal")
                    ));
                }
            }
        }
        return detail;
    }

    private void isiProdukContoh() throws SQLException {
        String sql = """
                INSERT INTO produk (nama, kategori, harga) VALUES (?, ?, ?)
                ON CONFLICT (nama) DO NOTHING
                """;

        try (Connection connection = KoneksiDatabase.bukaKoneksi();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            tambahProdukContoh(statement, "Mie Goreng", "Makanan", "15000");
            tambahProdukContoh(statement, "Burger", "Makanan", "20000");
            tambahProdukContoh(statement, "Kentang Goreng", "Makanan", "12000");
            tambahProdukContoh(statement, "Es Teh", "Minuman", "5000");
            tambahProdukContoh(statement, "Kopi", "Minuman", "10000");
            tambahProdukContoh(statement, "Kue", "Makanan", "8000");
            statement.executeBatch();
        }
    }

    private void tambahProdukContoh(PreparedStatement statement, String nama, String kategori, String harga)
            throws SQLException {
        statement.setString(1, nama);
        statement.setString(2, kategori);
        statement.setBigDecimal(3, new BigDecimal(harga));
        statement.addBatch();
    }
}
