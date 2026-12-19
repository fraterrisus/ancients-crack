package com.hitchhikerprod.ancients.ui;

import com.hitchhikerprod.ancients.AncientsApp;
import com.hitchhikerprod.ancients.data.Player;
import com.hitchhikerprod.ancients.data.SaveGame;
import com.hitchhikerprod.ancients.tasks.LoadSaveGameTask;
import com.hitchhikerprod.ancients.util.EnumFormat;
import com.hitchhikerprod.ancients.util.FileUtils;
import javafx.beans.value.ChangeListener;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.text.NumberFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class PartyPane extends AbstractPane<SaveGame> {
    private TabPane tabPane;

    public PartyPane(AncientsApp app) {
        super(app);
    }

    private SaveGame data;
    private ChangeListener<String> facingListener;

    @Override
    protected Task<SaveGame> getTask(String path) {
        if (Objects.nonNull(data)) {
            facing.textProperty().unbindBidirectional(data.facingProperty());
            x.textProperty().unbindBidirectional(data.xProperty());
            y.textProperty().unbindBidirectional(data.yProperty());
            level.textProperty().unbindBidirectional(data.dungeonLevelProperty());
        }
        return new LoadSaveGameTask(path);
    }

    @Override
    protected void loadData(SaveGame data) {
        this.data = data;

        final ObservableList<Tab> tabs = tabPane.getTabs();
        final ObservableList<Player> players = data.players();
        for (int i = 0; i < 4; i++) {
            final Tab tab = tabs.get(i + 1);
            tab.setText(FileUtils.reformat(players.get(i).nameProperty().get()));
        }

        facing.textProperty().bindBidirectional(data.facingProperty(), EnumFormat.getInstance(SaveGame.Facing.class));
        x.textProperty().bindBidirectional(data.xProperty(), NumberFormat.getIntegerInstance());
        y.textProperty().bindBidirectional(data.yProperty(), NumberFormat.getIntegerInstance());
        level.textProperty().bindBidirectional(data.dungeonLevelProperty(), NumberFormat.getIntegerInstance());
    }

    @Override
    protected Node build() {
        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.setSide(Side.TOP);

        final ObservableList<Tab> tabs = tabPane.getTabs();
        tabs.add(new Tab("Location", buildLocationTab()));
        tabs.add(new Tab("Player 1"));
        tabs.add(new Tab("Player 2"));
        tabs.add(new Tab("Player 3"));
        tabs.add(new Tab("Player 4"));
        return tabPane;
    }

    private TextField level;
    private TextField x;
    private TextField y;
    private MenuButton facing;

    private Node buildLocationTab() {
        final GridPane grid = new GridPane();

        final Label levelLabel = new Label("Dungeon Level");
        final TextField levelTF = new TextField();
        levelTF.setMaxWidth(25);
        grid.addRow(0, levelLabel, levelTF);
        this.level = levelTF;

        final Label coordsLabel = new Label("Coordinates");
        final TextField xTF = new TextField();
        xTF.setMaxWidth(50);
        final Label commaLabel = new Label(" , ");
        final TextField yTF = new TextField();
        yTF.setMaxWidth(50);
        final HBox coordsBox = new HBox(xTF, commaLabel, yTF);
        grid.addRow(1, coordsLabel, coordsBox);
        this.x = xTF;
        this.y = yTF;

        final Label facingLabel = new Label("Facing");
        final MenuButton facingMB = new MenuButton();
        final List<MenuItem> facings = Arrays.stream(SaveGame.Facing.values())
                .map(SaveGame.Facing::toString).map(MenuItem::new).toList();
        facings.forEach(mi -> mi.setOnAction(ev -> facingMB.setText(mi.getText())));
        facingMB.getItems().addAll(facings);
        grid.addRow(2, facingLabel, facingMB);
        this.facing = facingMB;

        return grid;
    }

}
