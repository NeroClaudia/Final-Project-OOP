module org.example.tugasakhirpbo {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.tugasakhirpbo to javafx.fxml;
    exports org.example.tugasakhirpbo;
}