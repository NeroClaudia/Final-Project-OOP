package com.example.tugasakhirpbo.database;

import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class KoneksiDatabase {
    private KoneksiDatabase() {
    }

    public static Connection bukaKoneksi() throws SQLException {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        String url = System.getenv().getOrDefault("DB_URL",
                dotenv.get("DB_URL", "jdbc:postgresql://localhost:5432/kasir_db"));
        String user = System.getenv().getOrDefault("DB_USER", dotenv.get("DB_USER"));
        String password = System.getenv().getOrDefault("DB_PASSWORD", dotenv.get("DB_PASSWORD"));

        if (user == null || user.isBlank() || password == null || password.isBlank()) {
            throw new SQLException("Isi DB_USER dan DB_PASSWORD pada file .env di folder root aplikasi.");
        }

        return DriverManager.getConnection(url, user, password);
    }
}
