package com.hitchhikerprod.ancients;

import com.hitchhikerprod.ancients.ui.RootWindow;
import com.hitchhikerprod.ancients.util.AppPreferences;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;
import java.util.Objects;

public class AncientsApp extends Application {
    private static final String UI_CSS = "/com/hitchhikerprod/ancients/ui/";

    private Stage stage;
    private Scene scene;
    private RootWindow root;

    @Override
    public void start(Stage stage) {
        this.stage = stage;

        this.root = new RootWindow(this);
        this.scene = new Scene(this.root.asParent());

        final AppPreferences appPrefs = AppPreferences.getInstance();
        setUISize(appPrefs.uiSizeProperty().get());
        appPrefs.uiSizeProperty().addListener((obs, oVal, nVal) -> setUISize(nVal));
        appPrefs.gameDataPathProperty().addListener((obs, oVal, nVal) -> refreshData());

        this.stage.setTitle("Ancients 1 Editor");
        this.stage.setScene(scene);
        this.stage.setResizable(true);
        this.setError("Loaded.");
        this.stage.show();
        this.stage.setOnCloseRequest(_ -> this.stop());
    }

    static void main() {
        launch();
    }

    public void stop() {
        Platform.exit();
    }

    public void setError(String msg) {
        this.root.setError(msg);
    }

    public void refreshData() {
        this.root.needsRefresh();
        setError("Cache cleared.");
    }

    private void setUISize(String size) {
        final URL baseUrl = this.getClass().getResource(UI_CSS + "base.css");
        final URL cssUrl = this.getClass().getResource(UI_CSS + size + ".css");
        this.scene.getStylesheets().setAll(
                Objects.requireNonNull(baseUrl).toString(),
                Objects.requireNonNull(cssUrl).toString()
        );
    }

    public String runOpenFileDialog(String header, String oldPath) {
        final FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(header);
        if (Objects.nonNull(oldPath)) {
            fileChooser.setInitialDirectory(new File(oldPath).getParentFile());
        }
        final File selected = fileChooser.showOpenDialog(this.stage);
        return (Objects.isNull(selected)) ? null : selected.getAbsolutePath();
    }
}
