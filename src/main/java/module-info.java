module org.example.dsy1102eft {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens org.example.dsy1102eft to javafx.fxml;
    opens org.example.dsy1102eft.controller to javafx.fxml;
    exports org.example.dsy1102eft;
}