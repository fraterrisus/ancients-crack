package com.hitchhikerprod.ancients;

import com.hitchhikerprod.ancients.ui.AppPreferences;
import com.hitchhikerprod.ancients.ui.IsParent;
import com.hitchhikerprod.ancients.ui.ItemsPane;
import com.hitchhikerprod.ancients.ui.MonstersPane;
import com.hitchhikerprod.ancients.ui.RootWindow;
import com.hitchhikerprod.ancients.ui.SpellsPane;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.Objects;

public class AncientsApp extends Application {
    private static final String UI_CSS = "/com/hitchhikerprod/ancients/ui/style.css";

    private Stage stage;
    private Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        this.stage = stage;

        final URL cssUrl = this.getClass().getResource(UI_CSS);
        if (Objects.isNull(cssUrl)) {
            throw new RuntimeException("Can't load styles file");
        }

        final IsParent root = RootWindow.getInstance();
        root.setApp(this);
        root.setStylesheets(cssUrl);
        this.scene = new Scene(root.asParent());

        AppPreferences.getInstance().gameDataPathProperty().addListener((obs, oVal, nVal) -> {
            MonstersPane.getInstance().needsRefresh();
            SpellsPane.getInstance().needsRefresh();
            ItemsPane.getInstance().needsRefresh();
        });

        this.stage.setTitle("Ancients 1 Editor");
        this.stage.setScene(scene);
        this.stage.setResizable(true);
        this.stage.show();
        this.stage.setOnCloseRequest(_ -> this.stop());
    }

    static void main() {
        launch();
    }

    public void stop() {
        Platform.exit();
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
