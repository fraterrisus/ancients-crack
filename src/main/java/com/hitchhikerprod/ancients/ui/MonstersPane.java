package com.hitchhikerprod.ancients.ui;

import com.hitchhikerprod.ancients.AncientsApp;
import com.hitchhikerprod.ancients.data.Monster;
import com.hitchhikerprod.ancients.tasks.LoadMonsterDataTask;
import com.hitchhikerprod.ancients.util.AppPreferences;
import com.hitchhikerprod.ancients.util.FileUtils;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class MonstersPane extends AbstractPane<MonstersPane.MonsterData> {
    public record MonsterData(List<Monster> monsters, Map<Integer, Image> portraits) {}

    private TableView<Monster> table;

    private MonsterData data;

    public MonstersPane(AncientsApp app) {
        super(app);
    }

    @Override
    protected Task<MonsterData> getTask(String path) {
        return new LoadMonsterDataTask(path);
    }

    @Override
    protected void loadData(MonsterData data) {
        this.data = data;
        this.table.getItems().setAll(data.monsters);
    }

    @Override
    protected Parent build() {
        final TableView<Monster> table = new TableView<>();

        final ObservableList<TableColumn<Monster, ?>> columns = table.getColumns();

        final TableColumn<Monster, Integer> portraitCol = new TableColumn<>("Portrait");
        portraitCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().portraitId));
        portraitCol.setCellFactory(
                col -> new TableCell<>() {
                    @Override
                    protected void updateItem(Integer item, boolean empty) {
                        super.updateItem(item, empty);
                        setAlignment(Pos.CENTER);
                        if (empty || Objects.isNull(item)) {
                            this.setGraphic(null);
                            this.setText("—");
                        } else {
                            this.setGraphic(new ImageView(data.portraits().get(item)));
                            this.setText(null);
                        }
                    }
                }
        );
        portraitCol.visibleProperty().bindBidirectional(AppPreferences.getInstance().showIconsProperty());
        columns.add(portraitCol);

        final TableColumn<Monster, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(FileUtils.reformat(cell.getValue().name)));
        nameCol.setPrefWidth(150);
        columns.add(nameCol);

        final TableColumn<Monster, Integer> groupCol = new TableColumn<>();
        final Label groupLabel = new Label("Group");
        groupLabel.setTooltip(new Tooltip("Maximum size of group"));
        groupCol.setGraphic(groupLabel);
        groupCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().maxGroup));
        groupCol.setCellFactory(CellFactories.centeredCellFactory());
        columns.add(groupCol);

        final TableColumn<Monster, Integer> hitDiceCol = new TableColumn<>();
        final Label hitDiceLabel = new Label("HD");
        hitDiceLabel.setTooltip(new Tooltip("Hit Dice: number of d8 to roll to generate Hit Points"));
        hitDiceCol.setGraphic(hitDiceLabel);
        hitDiceCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().hitDice));
        hitDiceCol.setCellFactory(CellFactories.centeredCellFactory());
        columns.add(hitDiceCol);

        final TableColumn<Monster, Integer> attacksCol = new TableColumn<>();
        final Label attacksLabel = new Label("Att");
        attacksLabel.setTooltip(new Tooltip("Number of attacks per round"));
        attacksCol.setGraphic(attacksLabel);
        attacksCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().attacksPerRound));
        attacksCol.setCellFactory(CellFactories.centeredCellFactory());
        columns.add(attacksCol);

        final TableColumn<Monster, Integer> damageCol = new TableColumn<>();
        final Label damageLabel = new Label("Dmg");
        damageLabel.setTooltip(new Tooltip("Maximum damage per attack"));
        damageCol.setGraphic(damageLabel);
        damageCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().maxDamage));
        damageCol.setCellFactory(CellFactories.centeredCellFactory());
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
        expCol.setCellFactory(CellFactories.centeredCellFactory());
        columns.add(expCol);

        final TableColumn<Monster, Integer> unk14Col = new TableColumn<>("0x14");
        unk14Col.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().unk_14));
        unk14Col.setCellFactory(CellFactories.centeredCellFactory());
        columns.add(unk14Col);

        final TableColumn<Monster, Integer> unk16Col = new TableColumn<>("0x16");
        unk16Col.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().unk_16));
        unk16Col.setCellFactory(CellFactories.centeredCellFactory());
        columns.add(unk16Col);

        final TableColumn<Monster, Integer> unk18Col = new TableColumn<>("0x18");
        unk18Col.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().unk_18));
        unk18Col.setCellFactory(CellFactories.centeredCellFactory());
        columns.add(unk18Col);

        final TableColumn<Monster, Integer> unk24Col = new TableColumn<>("0x24");
        unk24Col.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().unk_24));
        unk24Col.setCellFactory(CellFactories.centeredCellFactory());
        columns.add(unk24Col);

        final TableColumn<Monster, Integer> unk26Col = new TableColumn<>("0x26");
        unk26Col.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().unk_26));
        unk26Col.setCellFactory(CellFactories.centeredCellFactory());
        columns.add(unk26Col);

        final TableColumn<Monster, Integer> unk28Col = new TableColumn<>("0x28");
        unk28Col.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().unk_28));
        unk28Col.setCellFactory(CellFactories.centeredCellFactory());
        columns.add(unk28Col);

        this.table = table;
        return table;
    }

}
