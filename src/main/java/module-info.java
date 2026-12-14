module cl.diego.safebag {
    requires javafx.controls;
    requires javafx.fxml;

    requires java.sql;
    requires mysql.connector.j;

    opens cl.diego.safebag to javafx.fxml;
    opens cl.diego.safebag.controller to javafx.fxml;
    exports cl.diego.safebag;
}