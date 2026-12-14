module cl.diego.safebag {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.bootstrapfx.core;

    opens cl.diego.safebag to javafx.fxml;
    exports cl.diego.safebag;
}