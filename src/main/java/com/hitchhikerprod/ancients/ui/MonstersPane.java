package com.hitchhikerprod.ancients.ui;

import com.hitchhikerprod.ancients.AncientsApp;
import com.hitchhikerprod.ancients.data.Monster;
import com.hitchhikerprod.ancients.tasks.LoadMonsterDataTask;
import com.hitchhikerprod.ancients.util.FileUtils;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;

import java.util.Objects;
import java.util.concurrent.ExecutionException;

public class MonstersPane implements IsNode {
    private static final MonstersPane INSTANCE = new MonstersPane();

    public static MonstersPane getInstance() {
        return INSTANCE;
    }

    private final ScrollPane root;
    private final Label loadingLabel;
    private final TableView<Monster> monsterTable;
    private AncientsApp app;
    private boolean needsRefresh;

    private MonstersPane() {
        this.monsterTable = buildTable();

        this.loadingLabel = new Label("Loading...");

        this.root = new ScrollPane(this.monsterTable);
        this.root.setFitToWidth(true);
        this.root.setFitToHeight(true);

        this.needsRefresh = true;
    }

    @Override
    public Node asNode() {
        return root;
    }

    @Override
    public void setApp(AncientsApp app) {
        this.app = app;
    }

    public void needsRefresh() {
        this.needsRefresh = true;
    }

    public void refresh() {
        if (!this.needsRefresh) return;

        this.root.setContent(this.loadingLabel);

        final String gameDataPath = AppPreferences.getInstance().gameDataPathProperty().get();
        if (Objects.isNull(gameDataPath)) {
            final Alert alert = new Alert(Alert.AlertType.ERROR, "Game Data Path has not been set.");
            RootWindow.getInstance().setError("Failed.");
            this.root.setContent(null);
            alert.showAndWait();
            return;
        }

        final LoadMonsterDataTask task = new LoadMonsterDataTask(gameDataPath);
        task.setOnSucceeded((_) -> {
            try {
                this.monsterTable.getItems().setAll(task.get());
                this.needsRefresh = false;
                this.root.setContent(this.monsterTable);
            } catch (InterruptedException | ExecutionException e) {
                RootWindow.getInstance().setError("Loading monster data failed.");
            }
        });
        task.setOnFailed((_) -> {
            final Alert alert = new Alert(Alert.AlertType.ERROR, "Loading monster data failed.");
            RootWindow.getInstance().setError("Failed.");
            this.root.setContent(null);
            alert.showAndWait();
        });
        Thread.ofVirtual().start(task);
    }

    private TableView<Monster> buildTable() {
        final TableView<Monster> table = new TableView<>();

        final ObservableList<TableColumn<Monster, ?>> columns = table.getColumns();

        final TableColumn<Monster, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(FileUtils.reformat(cell.getValue().name)));
        columns.add(nameCol);

        final TableColumn<Monster, Integer> groupCol = new TableColumn<>();
        final Label groupLabel = new Label("Group");
        groupLabel.setTooltip(new Tooltip("Maximum size of group"));
        groupCol.setGraphic(groupLabel);
        groupCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().maxGroup));
        groupCol.setCellFactory(CellFactories.CENTERING_INTEGER_CELL_FACTORY);
        columns.add(groupCol);

        final TableColumn<Monster, Integer> hitDiceCol = new TableColumn<>();
        final Label hitDiceLabel = new Label("HD");
        hitDiceLabel.setTooltip(new Tooltip("Hit Dice: number of d8 to roll to generate Hit Points"));
        hitDiceCol.setGraphic(hitDiceLabel);
        hitDiceCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().hitDice));
        hitDiceCol.setCellFactory(CellFactories.CENTERING_INTEGER_CELL_FACTORY);
        columns.add(hitDiceCol);

        final TableColumn<Monster, Integer> attacksCol = new TableColumn<>();
        final Label attacksLabel = new Label("Att");
        attacksLabel.setTooltip(new Tooltip("Number of attacks per round"));
        attacksCol.setGraphic(attacksLabel);
        attacksCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().attacksPerRound));
        attacksCol.setCellFactory(CellFactories.CENTERING_INTEGER_CELL_FACTORY);
        columns.add(attacksCol);

        final TableColumn<Monster, Integer> damageCol = new TableColumn<>();
        final Label damageLabel = new Label("Dmg");
        damageLabel.setTooltip(new Tooltip("Maximum damage per attack"));
        damageCol.setGraphic(damageLabel);
        damageCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().maxDamage));
        damageCol.setCellFactory(CellFactories.CENTERING_INTEGER_CELL_FACTORY);
        columns.add(damageCol);

        final TableColumn<Monster, Boolean> specialCol = new TableColumn<>();
        final Label specialLabel = new Label("Special");
        specialLabel.setTooltip(new Tooltip("Does this creature have a special attack?"));
        specialCol.setGraphic(specialLabel);
        specialCol.setCellValueFactory(cell -> new ReadOnlyBooleanWrapper(cell.getValue().messageId != 0));
        specialCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                setAlignment(Pos.CENTER);
                this.setText(!empty && item ? "Yes" : "");
            }
        });
        columns.add(specialCol);

        final TableColumn<Monster, Integer> expCol = new TableColumn<>();
        final Label expLabel = new Label("XP");
        expLabel.setTooltip(new Tooltip("Divided four ways"));
        expCol.setGraphic(expLabel);
        expCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(2 * cell.getValue().experience));
        expCol.setCellFactory(CellFactories.CENTERING_INTEGER_CELL_FACTORY);
        columns.add(expCol);

        final TableColumn<Monster, Integer> unk14Col = new TableColumn<>("0x14");
        unk14Col.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().unk_14));
        unk14Col.setCellFactory(CellFactories.CENTERING_INTEGER_CELL_FACTORY);
        columns.add(unk14Col);

        final TableColumn<Monster, Integer> unk16Col = new TableColumn<>("0x16");
        unk16Col.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().unk_16));
        unk16Col.setCellFactory(CellFactories.CENTERING_INTEGER_CELL_FACTORY);
        columns.add(unk16Col);

        final TableColumn<Monster, Integer> unk18Col = new TableColumn<>("0x18");
        unk18Col.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().unk_18));
        unk18Col.setCellFactory(CellFactories.CENTERING_INTEGER_CELL_FACTORY);
        columns.add(unk18Col);

        final TableColumn<Monster, Integer> unk1eCol = new TableColumn<>("0x1e");
        unk1eCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().unk_1e));
        unk1eCol.setCellFactory(CellFactories.CENTERING_INTEGER_CELL_FACTORY);
        columns.add(unk1eCol);

        final TableColumn<Monster, Integer> unk24Col = new TableColumn<>("0x24");
        unk24Col.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().unk_24));
        unk24Col.setCellFactory(CellFactories.CENTERING_INTEGER_CELL_FACTORY);
        columns.add(unk24Col);

        final TableColumn<Monster, Integer> unk26Col = new TableColumn<>("0x26");
        unk26Col.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().unk_26));
        unk26Col.setCellFactory(CellFactories.CENTERING_INTEGER_CELL_FACTORY);
        columns.add(unk26Col);

        final TableColumn<Monster, Integer> unk28Col = new TableColumn<>("0x28");
        unk28Col.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().unk_28));
        unk28Col.setCellFactory(CellFactories.CENTERING_INTEGER_CELL_FACTORY);
        columns.add(unk28Col);
        
        return table;
    }

}
