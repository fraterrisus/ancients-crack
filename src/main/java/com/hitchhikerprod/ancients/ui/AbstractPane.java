package com.hitchhikerprod.ancients.ui;

import com.hitchhikerprod.ancients.AncientsApp;
import com.hitchhikerprod.ancients.util.AppPreferences;
import javafx.concurrent.Task;
import javafx.scene.Node;
import javafx.scene.control.*;

import java.util.Objects;
import java.util.concurrent.ExecutionException;

/* T = the return value of the file loading Task, i.e. List<Monster> */
public abstract class AbstractPane<T> {
    protected final ScrollPane root;
    protected final Label loadingLabel = new Label("Loading...");
    protected final Node tableView;
    protected final AncientsApp app;
    protected boolean needsRefresh;

    public AbstractPane(AncientsApp app) {
        this.app = app;

        this.tableView = build();

        final ScrollPane scroll = new ScrollPane(this.tableView);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        this.root = scroll;

        this.needsRefresh = true;
    }

    public Node asNode() {
        return root;
    }

    public void needsRefresh() {
        this.needsRefresh = true;
    }

    protected abstract Task<T> getTask(String path);

    protected abstract void loadData(T data);

    public void refresh() {
        if (!this.needsRefresh) return;

        this.root.setContent(this.loadingLabel);

        final String gameDataPath = AppPreferences.getInstance().gameDataPathProperty().get();
        if (Objects.isNull(gameDataPath)) {
            final Alert alert = new Alert(Alert.AlertType.ERROR, "Game Data Path has not been set.");
            this.app.setError("Failed.");
            this.root.setContent(null);
            alert.showAndWait();
            return;
        }

        final Task<T> task = getTask(gameDataPath);
        task.setOnSucceeded((_) -> {
            try {
                this.loadData(task.get());
                this.needsRefresh = false;
                this.root.setContent(this.tableView);
            } catch (InterruptedException | ExecutionException e) {
                this.app.setError("Loading data failed.");
            }
        });
        task.setOnFailed((_) -> {
            final Alert alert = new Alert(Alert.AlertType.ERROR, "Loading data failed.");
            this.app.setError("Failed.");
            this.root.setContent(null);
            alert.showAndWait();
        });
        Thread.ofVirtual().start(task);
    }

    protected abstract Node build();
}
