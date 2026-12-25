module com.moneymaster.moneymaster {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;

    opens com.moneymaster.moneymaster to javafx.fxml, com.google.gson;
    exports com.moneymaster.moneymaster;
}