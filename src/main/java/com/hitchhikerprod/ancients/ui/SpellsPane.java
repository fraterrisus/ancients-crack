package com.hitchhikerprod.ancients.ui;

import com.hitchhikerprod.ancients.AncientsApp;
import com.hitchhikerprod.ancients.data.Spell;
import com.hitchhikerprod.ancients.tasks.LoadSpellDataTask;
import com.hitchhikerprod.ancients.util.FileUtils;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

public class SpellsPane implements IsNode {
    private static final SpellsPane INSTANCE = new SpellsPane();

    public static SpellsPane getInstance() {
        return INSTANCE;
    }

    private final ScrollPane root;
    private final VBox tableBox;
    private final Label loadingLabel;
    private TableView<Spell> priestTable;
    private TableView<Spell> wizardTable;
    private AncientsApp app;
    private boolean needsRefresh;

    private SpellsPane() {
        this.tableBox = buildTables();

        this.loadingLabel = new Label("Loading...");

        this.root = new ScrollPane(this.tableBox);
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

        final LoadSpellDataTask task = new LoadSpellDataTask(gameDataPath);
        task.setOnSucceeded((_) -> {
            try {
                final List<List<Spell>> classes = task.get();
                this.priestTable.getItems().setAll(classes.getFirst());
                this.wizardTable.getItems().setAll(classes.getLast());
                this.needsRefresh = false;
                this.root.setContent(this.tableBox);
            } catch (InterruptedException | ExecutionException e) {
                RootWindow.getInstance().setError("Loading spell data failed.");
            }
        });
        task.setOnFailed((_) -> {
            final Alert alert = new Alert(Alert.AlertType.ERROR, "Loading spell data failed.");
            RootWindow.getInstance().setError("Failed.");
            this.root.setContent(null);
            alert.showAndWait();
        });
        Thread.ofVirtual().start(task);
    }

    private VBox buildTables() {
        final Label priestLabel = new Label("Priest Spells");
        this.priestTable = new TableView<>();
        final Label wizardLabel = new Label("Wizard Spells");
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
