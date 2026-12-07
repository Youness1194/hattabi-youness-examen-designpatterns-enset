module com.logistics {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.aspectj.runtime;
    requires java.logging;

    opens com.logistics;
    opens com.logistics.aspect;
    opens com.logistics.model;
    opens com.logistics.observer;
    opens com.logistics.pricing;
    opens com.logistics.security;
    opens com.logistics.ui;

    exports com.logistics;
    exports com.logistics.aspect;
    exports com.logistics.model;
    exports com.logistics.observer;
    exports com.logistics.pricing;
    exports com.logistics.security;
    exports com.logistics.ui;
}
