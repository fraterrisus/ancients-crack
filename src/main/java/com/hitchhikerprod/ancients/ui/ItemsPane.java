package com.hitchhikerprod.ancients.ui;

import com.hitchhikerprod.ancients.AncientsApp;
import com.hitchhikerprod.ancients.data.Item;
import com.hitchhikerprod.ancients.tasks.LoadItemDataTask;
import com.hitchhikerprod.ancients.util.FileUtils;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.scene.Parent;
import javafx.scene.control.*;

import java.util.List;
import java.util.stream.Collectors;

public class ItemsPane extends AbstractPane<List<Item>> {
    private TableView<Item> table;

    public ItemsPane(AncientsApp app) {
        super(app);
    }

    @Override
    protected Task<List<Item>> getTask(String path) {
        return new LoadItemDataTask(path);
    }

    @Override
    protected void loadData(List<Item> data) {
        this.table.getItems().setAll(data);
    }

    @Override
    protected Parent build() {
        final TableView<Item> table = new TableView<>();

        final ObservableList<TableColumn<Item, ?>> columns = table.getColumns();

        final TableColumn<Item, Integer> valueCol = new TableColumn<>();
        final Label valueLabel = new Label("Value");
        valueLabel.setTooltip(new Tooltip("Sells for 1/4"));
        valueCol.setGraphic(valueLabel);
        valueCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().value));
        valueCol.setCellFactory(CellFactories.centeredCellFactory());
        columns.add(valueCol);

        final TableColumn<Item, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(FileUtils.reformat(cell.getValue().name)));
        nameCol.setPrefWidth(150);
        columns.add(nameCol);

        final TableColumn<Item, Integer> countCol = new TableColumn<>();
        final Label countLabel = new Label("Count");
        countLabel.setTooltip(new Tooltip("Size of bundle when found or purchased"));
        countCol.setGraphic(countLabel);
        countCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().count));
        countCol.setCellFactory(CellFactories.centeredCellFactory());
        columns.add(countCol);

        final TableColumn<Item, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().type.name()));
        typeCol.setCellFactory(CellFactories.centeredCellFactory());
        columns.add(typeCol);

        final TableColumn<Item, Integer> powerCol = new TableColumn<>();
        final Label powerLabel = new Label("Power");
        powerLabel.setTooltip(new Tooltip("Damage for weapons, AC for armor"));
        powerCol.setGraphic(powerLabel);
        powerCol.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().power));
        powerCol.setCellFactory(CellFactories.centeredCellFactory());
        columns.add(powerCol);

        final TableColumn<Item, String> slotsCol = new TableColumn<>("Slots");
        slotsCol.setCellValueFactory(cell -> {
            final String set = cell.getValue().slots.stream()
                    .map(Enum::name)
                    .collect(Collectors.joining(", "));
            return new ReadOnlyStringWrapper(set);
        });
        columns.add(slotsCol);

        final TableColumn<Item, String> usedByCol = new TableColumn<>("Used By");
        usedByCol.setCellValueFactory(cell -> {
            final String set = cell.getValue().usedBy.stream()
                    .map(Enum::name)
                    .map(x -> x.substring(0, 1))
                    .collect(Collectors.joining(" "));
            return new ReadOnlyStringWrapper(set);
        });
        usedByCol.setCellFactory(CellFactories.centeredCellFactory());
        columns.add(usedByCol);

        this.table = table;
        return table;
    }
}
