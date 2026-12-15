module org.example.tugasakhirpbo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;

    opens com.example.tugasakhirpbo to javafx.fxml;
    exports com.example.tugasakhirpbo;
    exports com.example.tugasakhirpbo.controller;
    exports com.example.tugasakhirpbo.model;
    exports com.example.tugasakhirpbo.pembayaran;
    opens com.example.tugasakhirpbo.controller to javafx.fxml;
}