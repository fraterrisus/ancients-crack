package com.hitchhikerprod.ancients.ui;

import com.hitchhikerprod.ancients.AncientsApp;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.util.Pair;

import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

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

    private static final List<Pair<String, Class<? extends AbstractPane<?>>>> TABS = List.of(
            new Pair<>("Party", PartyPane.class),
            new Pair<>("Items", ItemsPane.class),
            new Pair<>("Maps", MapsPane.class),
            new Pair<>("Monsters", MonstersPane.class),
            new Pair<>("Spells", SpellsPane.class)
    );

    private Node buildTabPane() {
        final TabPane tabPane = new TabPane();
        tabPane.setId("tab-pane");
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.setSide(Side.TOP);
        final ObservableList<Tab> tabs = tabPane.getTabs();

        final Node prefsPane = new PreferencesPane(app).asNode();
        prefsPane.setId("preferences-pane");
        final Tab prefsTab = new Tab("Preferences", prefsPane);
        prefsTab.setOnSelectionChanged(ev -> setError(""));
        tabs.add(prefsTab);

        for (var entry : TABS) {
            try {
                final AbstractPane<?> pane = entry.getValue()
                        .getDeclaredConstructor(AncientsApp.class)
                        .newInstance(app);
                final Node node = pane.asNode();
                node.setId(entry.getKey().toLowerCase() + "-pane");
                final Tab tab = new Tab(entry.getKey(), node);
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

        final HBox statusBar = new HBox(this.status);
        statusBar.setId("status-pane");
        return statusBar;
    }
}
