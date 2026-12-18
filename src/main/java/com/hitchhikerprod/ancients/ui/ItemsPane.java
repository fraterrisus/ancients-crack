package com.hitchhikerprod.ancients.ui;

import com.hitchhikerprod.ancients.AncientsApp;
import com.hitchhikerprod.ancients.data.Item;
import com.hitchhikerprod.ancients.tasks.LoadItemDataTask;
import com.hitchhikerprod.ancients.util.FileUtils;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.*;

import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

public class ItemsPane implements IsNode {
    private static final ItemsPane INSTANCE = new ItemsPane();

    public static ItemsPane getInstance() {
        return INSTANCE;
    }

    private final ScrollPane root;
    private final Label loadingLabel;
    private final TableView<Item> table;
    private AncientsApp app;
    private boolean needsRefresh;

    private ItemsPane() {
        this.table = buildTable();

        this.loadingLabel = new Label("Loading...");

        this.root = new ScrollPane(this.table);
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

        final LoadItemDataTask task = new LoadItemDataTask(gameDataPath);
        task.setOnSucceeded((_) -> {
            try {
                this.table.getItems().setAll(task.get());
                this.needsRefresh = false;
                this.root.setContent(this.table);
            } catch (InterruptedException | ExecutionException e) {
                RootWindow.getInstance().setError("Loading Item data failed.");
            }
        });
        task.setOnFailed((_) -> {
            final Alert alert = new Alert(Alert.AlertType.ERROR, "Loading Item data failed.");
            RootWindow.getInstance().setError("Failed.");
            this.root.setContent(null);
            alert.showAndWait();
        });
        Thread.ofVirtual().start(task);
    }

    private TableView<Item> buildTable() {
        final TableView<Item> table = new TableView<>();

        final ObservableList<TableColumn<Item, ?>> columns = table.getColumns();

        //    public final String name;
        //    public final int count;
        //    public final Type type;
        //    public final int value;
        //    public final int power;
        //    public final int portraitId;
        //    public final int id;
        //    public final EnumSet<Profession> usedBy;
        //    public final EnumSet<Slot> slots;
        //    public final int unk_0x1e;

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

        return table;
    }
}
