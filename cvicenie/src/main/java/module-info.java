module com.example.cvicenie {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.example.cvicenie to javafx.fxml;
    exports com.example.cvicenie;
}