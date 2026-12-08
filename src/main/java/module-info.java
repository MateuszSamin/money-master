module com.moneymaster.moneymaster {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.moneymaster.moneymaster to javafx.fxml;
    exports com.moneymaster.moneymaster;
}