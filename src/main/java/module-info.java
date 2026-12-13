module com.hitchhikerprod.ancients {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;


    opens com.hitchhikerprod.ancients to javafx.fxml;
    exports com.hitchhikerprod.ancients;
}
