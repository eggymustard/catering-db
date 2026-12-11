module com.example.cateringdb {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.example.cateringdb to javafx.fxml;
    opens com.example.cateringdb.controller to javafx.fxml;
    exports com.example.cateringdb;
}