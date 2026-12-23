package com.hitchhikerprod.ancients.ui;

import com.hitchhikerprod.ancients.AncientsApp;
import com.hitchhikerprod.ancients.data.Spell;
import com.hitchhikerprod.ancients.tasks.LoadSpellDataTask;
import com.hitchhikerprod.ancients.util.FileUtils;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

public class SpellsPane extends AbstractPane<List<List<Spell>>> {
    private TableView<Spell> priestTable;
    private TableView<Spell> wizardTable;

    public SpellsPane(AncientsApp app) {
        super(app);
    }

    @Override
    protected Task<List<List<Spell>>> getTask(String path) {
        return new LoadSpellDataTask(path);
    }

    @Override
    protected void loadData(List<List<Spell>> data) {
        this.priestTable.getItems().setAll(data.getFirst());
        this.wizardTable.getItems().setAll(data.getLast());
    }

    @Override
    protected Parent build() {
        final HBox priestLabel = new HBox(new Label("Priest Spells"));
        priestLabel.getStyleClass().add("section-header");
        this.priestTable = new TableView<>();
        final HBox wizardLabel = new HBox(new Label("Wizard Spells"));
        wizardLabel.getStyleClass().add("section-header");
        this.wizardTable = new TableView<>();
        final VBox vBox = new VBox(priestLabel, priestTable, wizardLabel, wizardTable);

        final ObservableList<TableColumn<Spell, ?>> priestCols = this.priestTable.getColumns();
        final ObservableList<TableColumn<Spell, ?>> wizardCols = this.wizardTable.getColumns();

        final Supplier<TableColumn<Spell, String>> nameColFactory = () -> {
            final TableColumn<Spell, String> nameCol = new TableColumn<>("Name");
            nameCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(FileUtils.reformat(cell.getValue().name)));
            nameCol.setPrefWidth(150);
            return nameCol;
        };
        priestCols.add(nameColFactory.get());
        wizardCols.add(nameColFactory.get());

        final Supplier<TableColumn<Spell, Integer>> groupColFactory = () -> {
            final TableColumn<Spell, Integer> groupCol = new TableColumn<>();
            final Label groupLabel = new Label("Power");
            groupCol.setGraphic(groupLabel);
            groupCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().powerCost));
            groupCol.setCellFactory(CellFactories.centeredCellFactory());
            return groupCol;
        };
        priestCols.add(groupColFactory.get());
        wizardCols.add(groupColFactory.get());

        final Supplier<TableColumn<Spell, String>> whenColFactory = () -> {
            final TableColumn<Spell, String> whenCol = new TableColumn<>("When");
            whenCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().when.name()));
            whenCol.setCellFactory(CellFactories.centeredCellFactory());
            return whenCol;
        };
        priestCols.add(whenColFactory.get());
        wizardCols.add(whenColFactory.get());

        final BiFunction<
                String,
                Function<Spell, Integer>,
                TableColumn<Spell, Integer>
                > unknownColFactory = (label, getter) -> {
            final TableColumn<Spell, Integer> unkCol = new TableColumn<>(label);
            unkCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(getter.apply(cell.getValue())));
            unkCol.setCellFactory(CellFactories.centeredCellFactory());
            return unkCol;
        };
        priestCols.add(unknownColFactory.apply("0x10", s -> s.unk_10));
        priestCols.add(unknownColFactory.apply("0x12", s -> s.unk_12));
        priestCols.add(unknownColFactory.apply("0x18", s -> s.unk_18));
        wizardCols.add(unknownColFactory.apply("0x10", s -> s.unk_10));
        wizardCols.add(unknownColFactory.apply("0x12", s -> s.unk_12));
        wizardCols.add(unknownColFactory.apply("0x18", s -> s.unk_18));

        return vBox;
    }
}
