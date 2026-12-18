package com.hitchhikerprod.ancients.ui;

import com.hitchhikerprod.ancients.AncientsApp;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;

import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RootWindow {
    private final BorderPane root;
    private AncientsApp app;
    private Label status = new Label();
    private List<AbstractPane<?>> panes;

    public RootWindow(AncientsApp app) {
        this.app = app;
        this.panes = new ArrayList<>();

        root = new BorderPane();
        //root.setTop(buildMenuBar());
        root.setCenter(buildTabPane());
        root.setBottom(buildStatusBar());
        BorderPane.setAlignment(root, Pos.TOP_LEFT);
    }

    public Parent asParent() {
        return root;
    }

    public void setStylesheets(URL url) {
        this.root.getStylesheets().add(url.toExternalForm());
    }

    public void setError(String msg) {
        this.status.setText(msg);
    }

    public void needsRefresh() {
        this.panes.forEach(AbstractPane::needsRefresh);
    }

    private static final Map<String, Class<? extends AbstractPane<?>>> TABS = Map.of(
            "Monsters", MonstersPane.class,
            "Spells", SpellsPane.class,
            "Items", ItemsPane.class
    );

    private Node buildTabPane() {
        final TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.setSide(Side.TOP);
        final ObservableList<Tab> tabs = tabPane.getTabs();

        final Tab prefsTab = new Tab("Preferences", new PreferencesPane(app).asNode());
        prefsTab.setOnSelectionChanged(ev -> {
            setError("");
        });
        tabs.add(prefsTab);

        final Tab partyTab = new Tab("Party", null);
        tabs.add(partyTab);

        for (var entry : TABS.entrySet()) {
            try {
                final AbstractPane<?> pane = entry.getValue()
                        .getDeclaredConstructor(AncientsApp.class)
                        .newInstance(app);
                final Tab tab = new Tab(entry.getKey(), pane.asNode());
                tab.setOnSelectionChanged((_) -> {
                    setError("");
                    if (tab.isSelected()) pane.refresh();
                });
                tabs.add(tab);
                this.panes.add(pane);
            } catch (InvocationTargetException | InstantiationException | IllegalAccessException |
                     NoSuchMethodException e) {
                throw new RuntimeException(e);
            }
        }

        return tabPane;
    }

    private Node buildStatusBar() {
        this.status = new Label();
        return this.status;
    }
}
