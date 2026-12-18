package com.hitchhikerprod.ancients.ui;

import com.hitchhikerprod.ancients.AncientsApp;
import javafx.beans.property.StringProperty;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.io.File;
import java.io.InputStream;
import java.util.Objects;

public class PreferencesPane implements IsNode {
    private static final PreferencesPane INSTANCE = new PreferencesPane();

    public static PreferencesPane getInstance() {
        return INSTANCE;
    }

    private final Parent root;
    private AncientsApp app;

    private PreferencesPane() {
        this.root = build();
    }

    @Override
    public Node asNode() {
        return root;
    }

    @Override
    public void setApp(AncientsApp app) {
        this.app = app;
    }

    private Parent build() {
        final StringProperty gameDataPathProperty = AppPreferences.getInstance().gameDataPathProperty();

        final GridPane grid = new GridPane();

        final Label gameDataPathLabel = new Label("Path to game data");

        final InputStream folderImageData = Objects.requireNonNull(getClass().getResourceAsStream("open-folder.png"));
        final Image folderImage = new Image(folderImageData, 16, 16, true, true);

        final Button gameDataPathButton = new Button();
        gameDataPathButton.setGraphic(new ImageView(folderImage));
        gameDataPathButton.setOnAction(_ -> this.runFileChooser(gameDataPathProperty));

        final Label gameDataPathValue = new Label("not loaded");
        gameDataPathValue.textProperty().bindBidirectional(gameDataPathProperty);

        final HBox gameDataPathBox = new HBox(gameDataPathButton, gameDataPathValue);

        grid.addRow(0, gameDataPathLabel, gameDataPathBox);

        final ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);

        return scroll;
    }

    private void runFileChooser(StringProperty prop) {
        final String oldPath = prop.get();
        final File selected = new File(app.runOpenFileDialog("Select game data", oldPath));
        if (selected.isDirectory()) {
            prop.set(selected.getPath());
        } else {
            prop.set(selected.getParent());
        }
    }
}
