module com.example.crud2 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.example.crud2 to javafx.fxml;
    exports com.example.crud2;
}