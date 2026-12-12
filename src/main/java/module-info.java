module com.hitchhikerprod.ancients {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.hitchhikerprod.ancients to javafx.fxml;
    exports com.hitchhikerprod.ancients;
}