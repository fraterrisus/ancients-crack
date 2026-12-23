package com.hitchhikerprod.ancients.ui;

import com.hitchhikerprod.ancients.AncientsApp;
import com.hitchhikerprod.ancients.util.AppPreferences;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.StringProperty;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.io.File;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class PreferencesPane {
    private static final String PREF_LABEL = "pref-label";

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
        final AppPreferences prefs = AppPreferences.getInstance();
        final StringProperty gameDataPathProperty = prefs.gameDataPathProperty();
        final StringProperty uiSizeProperty = prefs.uiSizeProperty();
        final BooleanProperty showIconsProperty = prefs.showIconsProperty();

        final GridPane grid = new GridPane();
        grid.getStyleClass().add("grid-pane");
        int row = 0;

        // *****

        final Label sizeLabel = new Label("Interface size");
        sizeLabel.getStyleClass().add(PREF_LABEL);

        final MenuButton sizeMB = new MenuButton();
        final List<MenuItem> sizes = Stream.of("small", "medium", "large").map(MenuItem::new).toList();
        sizes.forEach(mi -> mi.setOnAction(ev -> sizeMB.setText(mi.getText())));
        sizeMB.getItems().addAll(sizes);
        sizeMB.textProperty().bindBidirectional(uiSizeProperty);
        final HBox sizeBox = new HBox(sizeMB);
        grid.addRow(row++, sizeLabel, sizeBox);

        // *****

        final Label gameDataPathLabel = new Label("Path to game data");
        gameDataPathLabel.getStyleClass().add(PREF_LABEL);

        final InputStream folderImageData = Objects.requireNonNull(getClass().getResourceAsStream("open-folder.png"));
        final Image folderImage = new Image(folderImageData, 16, 16, true, true);
        final Button pickFolderButton = new Button();
        pickFolderButton.setGraphic(new ImageView(folderImage));
        pickFolderButton.setTooltip(new Tooltip("Choose new directory"));
        pickFolderButton.setOnAction(_ -> this.runFileChooser(gameDataPathProperty));

        final InputStream reloadImageData = Objects.requireNonNull(getClass().getResourceAsStream("cycle.png"));
        final Image reloadImage = new Image(reloadImageData, 16, 16, true, true);
        final Button reloadButton = new Button();
        reloadButton.setGraphic(new ImageView(reloadImage));
        reloadButton.setTooltip(new Tooltip("Reload all data from disk"));
        reloadButton.setOnAction(_ -> app.refreshData());

        final Label gameDataPathValue = new Label("not loaded");
        gameDataPathValue.textProperty().bindBidirectional(gameDataPathProperty);

        final HBox gameDataPathBox = new HBox(reloadButton, pickFolderButton, gameDataPathValue);
        gameDataPathBox.setAlignment(Pos.CENTER_LEFT);
        gameDataPathBox.setSpacing(10.0);

        grid.addRow(row++, gameDataPathLabel, gameDataPathBox);

        // *****

        final Label portraitLabel = new Label("Show Portraits");
        portraitLabel.setTooltip(new Tooltip("Expands data tables to show portraits; disable to compact tables"));
        portraitLabel.getStyleClass().add(PREF_LABEL);

        final CheckBox portraitCB = new CheckBox();
        portraitCB.selectedProperty().bindBidirectional(showIconsProperty);

        final HBox portraitBox = new HBox(portraitCB);
        portraitBox.setAlignment(Pos.CENTER_LEFT);
        portraitBox.setSpacing(10.0);

        grid.addRow(row++, portraitLabel, portraitBox);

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
