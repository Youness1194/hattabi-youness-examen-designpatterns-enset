module com {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.aspectj.runtime;
    requires java.logging;

    opens com.logistics to javafx.fxml, org.junit.platform.commons;

    exports com.logistics;
}
