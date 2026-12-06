module org.example.tugasakhirpbo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;
    requires io.github.cdimascio.dotenv.java;


    opens com.example.tugasakhirpbo to javafx.fxml;
    exports com.example.tugasakhirpbo;
    exports com.example.tugasakhirpbo.controller;
    opens com.example.tugasakhirpbo.controller to javafx.fxml;
}