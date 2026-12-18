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

public class PreferencesPane {
    protected final ScrollPane root;
    protected final Node tableView;
    protected final AncientsApp app;

    public PreferencesPane(AncientsApp app) {
        this.app = app;

        this.tableView = build();

        final ScrollPane scroll = new ScrollPane(this.tableView);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        this.root = scroll;
    }

    public Node asNode() {
        return this.root;
    }

    protected Parent build() {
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

        return grid;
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
