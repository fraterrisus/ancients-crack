package com.hitchhikerprod.ancients.ui;

import com.hitchhikerprod.ancients.AncientsApp;
import com.hitchhikerprod.ancients.tasks.LoadMapsTask;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.List;

public class MapsPane extends AbstractPane<List<Image>> {
    private TabPane tabPane;

    public MapsPane(AncientsApp app) {
        super(app);
    }

    @Override
    protected Task<List<Image>> getTask(String path) {
        final ObservableList<Tab> tabs = this.tabPane.getTabs();
        for (int i = 0; i < 10; i++) {
            tabs.get(i).setContent(null);
        }
        return new LoadMapsTask(path);
    }

    @Override
    protected void loadData(List<Image> data) {
        final ObservableList<Tab> tabs = this.tabPane.getTabs();
        for (int i = 0; i < 10; i++) {
            tabs.get(i).setContent(new ImageView(data.get(i)));
        }
    }

    @Override
    protected Node build() {
        this.tabPane = new TabPane();
        this.tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        final ObservableList<Tab> tabs = this.tabPane.getTabs();
        tabs.add(new Tab("Town"));
        for (int i = 1; i < 10; i++) tabs.add(new Tab("Level " + i));
        return this.tabPane;
    }
}
