package com.example.tugasakhirpbo.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class KoneksiDatabase {
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/kasir_db";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "123";

    private KoneksiDatabase() {
    }

    public static Connection bukaKoneksi() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}
