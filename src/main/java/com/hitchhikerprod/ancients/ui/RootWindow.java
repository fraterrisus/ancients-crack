package com.hitchhikerprod.ancients.ui;

import com.hitchhikerprod.ancients.AncientsApp;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;

import java.net.URL;

public class RootWindow {
    private static final RootWindow INSTANCE = new RootWindow();

    public static RootWindow getInstance() {
        return INSTANCE;
    }

    private final BorderPane root;
    private AncientsApp app;
    private Label status = new Label();

    private RootWindow() {
        root = new BorderPane();
        //root.setTop(buildMenuBar());
        root.setCenter(buildTabPane());
        root.setBottom(buildStatusBar());
        BorderPane.setAlignment(root, Pos.TOP_LEFT);
    }

    public Parent asParent() {
        return root;
    }

    public void setApp(AncientsApp app) {
        this.app = app;
        PreferencesPane.getInstance().setApp(app);
        MonstersPane.getInstance().setApp(app);
    }

    public void setStylesheets(URL url) {
        this.root.getStylesheets().add(url.toExternalForm());
    }

    public void setError(String msg) {
        this.status.setText(msg);
    }

    public void needsRefresh() {
        MonstersPane.getInstance().needsRefresh();
        SpellsPane.getInstance().needsRefresh();
        ItemsPane.getInstance().needsRefresh();
    }

    private Node buildTabPane() {
        final TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setSide(Side.TOP);

        final Tab prefsTab = new Tab("Preferences", PreferencesPane.getInstance().asNode());
        prefsTab.setOnSelectionChanged(ev -> {
            setError("");
        });

        final Tab partyTab = new Tab("Party", null);

        final Tab monstersTab = new Tab("Monsters", MonstersPane.getInstance().asNode());
        monstersTab.setOnSelectionChanged(ev -> {
            setError("");
            if (monstersTab.isSelected()) MonstersPane.getInstance().refresh();
        });

        final Tab spellsTab = new Tab("Spells", SpellsPane.getInstance().asNode());
        spellsTab.setOnSelectionChanged(ev -> {
            setError("");
            if (spellsTab.isSelected()) SpellsPane.getInstance().refresh();
        });

        final Tab itemsTab = new Tab("Items", ItemsPane.getInstance().asNode());
        itemsTab.setOnSelectionChanged(ev -> {
            setError("");
            if (itemsTab.isSelected()) ItemsPane.getInstance().refresh();
        });

        tabs.getTabs().addAll(prefsTab, partyTab, itemsTab, spellsTab, monstersTab);
        return tabs;
    }

    private Node buildStatusBar() {
        this.status = new Label();
        return this.status;
    }
}
