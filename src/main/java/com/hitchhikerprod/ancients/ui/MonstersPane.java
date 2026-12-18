package com.hitchhikerprod.ancients.ui;

import com.hitchhikerprod.ancients.AncientsApp;
import com.hitchhikerprod.ancients.data.Monster;
import com.hitchhikerprod.ancients.util.FileUtils;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.util.Callback;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MonstersPane implements IsNode {
    private static final MonstersPane INSTANCE = new MonstersPane();

    public static MonstersPane getInstance() {
        return INSTANCE;
    }

    private final Parent root;
    private final TableView<Monster> monsterTable;
    private AncientsApp app;
    private boolean needsRefresh;

    private MonstersPane() {
        this.monsterTable = buildTable();
        this.root = buildRoot();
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

        final String gameDataPath = AppPreferences.getInstance().gameDataPathProperty().get();
        if (Objects.isNull(gameDataPath)) {
            RootWindow.getInstance().setError("Game Data Path has not been set.");
        }

        final List<Monster> monsters = new ArrayList<>();
        try (final RandomAccessFile f = new RandomAccessFile(gameDataPath + "/MONDATA.DTA", "r")) {
            final byte[] data = new byte[Math.toIntExact(f.length())];
            f.readFully(data);

            for (int pointer = 0; pointer < f.length(); pointer += 0x2e) {
                final Monster mon = Monster.from(data, pointer);
                if (Objects.nonNull(mon)) monsters.add(mon);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        this.monsterTable.getItems().setAll(monsters);
        this.needsRefresh = false;
    }

    private TableView<Monster> buildTable() {
        final TableView<Monster> table = new TableView<>();

        final Callback<TableColumn<Monster, Integer>, TableCell<Monster, Integer>> centeringCellFactory =
                col -> new TableCell<>() {
                    @Override
                    protected void updateItem(Integer item, boolean empty) {
                        super.updateItem(item, empty);
                        setAlignment(Pos.CENTER);
                        this.setText(empty ? "—" : item.toString());
                    }
                };

        final ObservableList<TableColumn<Monster, ?>> columns = table.getColumns();

        final TableColumn<Monster, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(FileUtils.reformat(cell.getValue().name)));
        columns.add(nameCol);

        final TableColumn<Monster, Integer> groupCol = new TableColumn<>();
        final Label groupLabel = new Label("Group");
        groupLabel.setTooltip(new Tooltip("Maximum size of group"));
        groupCol.setGraphic(groupLabel);
        groupCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().maxGroup));
        groupCol.setCellFactory(centeringCellFactory);
        columns.add(groupCol);

        final TableColumn<Monster, Integer> hitDiceCol = new TableColumn<>();
        final Label hitDiceLabel = new Label("HD");
        hitDiceLabel.setTooltip(new Tooltip("Hit Dice: number of d8 to roll to generate Hit Points"));
        hitDiceCol.setGraphic(hitDiceLabel);
        hitDiceCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().hitDice));
        hitDiceCol.setCellFactory(centeringCellFactory);
        columns.add(hitDiceCol);

        final TableColumn<Monster, Integer> attacksCol = new TableColumn<>();
        final Label attacksLabel = new Label("Att");
        attacksLabel.setTooltip(new Tooltip("Number of attacks per round"));
        attacksCol.setGraphic(attacksLabel);
        attacksCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().attacksPerRound));
        attacksCol.setCellFactory(centeringCellFactory);
        columns.add(attacksCol);

        final TableColumn<Monster, Integer> damageCol = new TableColumn<>();
        final Label damageLabel = new Label("Dmg");
        damageLabel.setTooltip(new Tooltip("Maximum damage per attack"));
        damageCol.setGraphic(damageLabel);
        damageCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().maxDamage));
        damageCol.setCellFactory(centeringCellFactory);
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
        expCol.setCellFactory(centeringCellFactory);
        columns.add(expCol);

        return table;
    }

    private Parent buildRoot() {
        final ScrollPane scroll = new ScrollPane(this.monsterTable);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);

        return scroll;
    }
}
