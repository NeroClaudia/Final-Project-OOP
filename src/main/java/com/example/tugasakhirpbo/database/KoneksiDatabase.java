package com.example.tugasakhirpbo.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Membuka koneksi PostgreSQL menggunakan kredensial dari file {@code database.properties}
 * (atau lokasi lain melalui properti Java {@code -Dkasir.config=...}).
 */
public final class KoneksiDatabase {
    private static final String PATH_KONFIGURASI = "kasir.config";
    private static final String FILE_KONFIGURASI_DEFAULT = "database.properties";

    private KoneksiDatabase() {
    }

    public static Connection bukaKoneksi() throws SQLException {
        Properties konfigurasi = muatKonfigurasi();
        return DriverManager.getConnection(
                konfigurasi.getProperty("db.url"),
                konfigurasi.getProperty("db.user"),
                konfigurasi.getProperty("db.password"));
    }

    private static Properties muatKonfigurasi() throws SQLException {
        String path = System.getProperty(PATH_KONFIGURASI, FILE_KONFIGURASI_DEFAULT);
        Properties konfigurasi = new Properties();
        try (InputStream input = Files.newInputStream(Path.of(path))) {
            konfigurasi.load(input);
        } catch (IOException exception) {
            throw new SQLException("File konfigurasi database tidak dapat dibaca: " + path
                    + ". Salin database.properties.example menjadi database.properties dan isi kredensialnya.",
                    exception);
        }

        for (String properti : new String[]{"db.url", "db.user", "db.password"}) {
            if (konfigurasi.getProperty(properti) == null || konfigurasi.getProperty(properti).isBlank()) {
                throw new SQLException("Properti " + properti + " belum diisi pada file: " + path);
            }
        }
        return konfigurasi;
    }
}
