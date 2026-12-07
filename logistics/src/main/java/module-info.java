module com {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.logistics to javafx.fxml;

    exports com.logistics;
}
