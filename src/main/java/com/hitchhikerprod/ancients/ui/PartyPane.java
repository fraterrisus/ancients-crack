package com.hitchhikerprod.ancients.ui;

import com.hitchhikerprod.ancients.AncientsApp;
import com.hitchhikerprod.ancients.data.Item;
import com.hitchhikerprod.ancients.data.Player;
import com.hitchhikerprod.ancients.data.Profession;
import com.hitchhikerprod.ancients.data.SaveGame;
import com.hitchhikerprod.ancients.tasks.LoadSaveGameTask;
import com.hitchhikerprod.ancients.util.EnumFormat;
import com.hitchhikerprod.ancients.util.FileUtils;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class PartyPane extends AbstractPane<SaveGame> {
    private TabPane tabPane;

    private SaveGame data;
    private LocationFields locationFields;
    private final List<PlayerFields> playerFields;

    public PartyPane(AncientsApp app) {
        playerFields = new ArrayList<>();
        super(app);
    }

    @Override
    protected Task<SaveGame> getTask(String path) {
        if (Objects.nonNull(data)) {
            locationFields.unbind(data);
            for (int i = 0; i < 4; i++) {
                playerFields.get(i).unbind(data.players().get(i));
            }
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

        locationFields.bind(data);
        for (int i = 0; i < 4; i++) {
            playerFields.get(i).bind(data.players().get(i));
        }
    }

    @Override
    protected Node build() {
        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.setSide(Side.TOP);

        final ObservableList<Tab> tabs = tabPane.getTabs();
        tabs.add(new Tab("Location", buildLocationTab()));
        tabs.add(new Tab("Player 1", buildPlayerTab()));
        tabs.add(new Tab("Player 2", buildPlayerTab()));
        tabs.add(new Tab("Player 3", buildPlayerTab()));
        tabs.add(new Tab("Player 4", buildPlayerTab()));
        return tabPane;
    }

    private Node buildLocationTab() {
        final GridPane grid = new GridPane();
        grid.setId("location-grid");

        final Label levelLabel = new Label("Dungeon Level");
        final TextField levelTF = new TextField();
        levelTF.setMaxWidth(50);
        levelTF.setAlignment(Pos.BASELINE_CENTER);
        grid.addRow(0, levelLabel, levelTF);

        final Label coordsLabel = new Label("Coordinates");
        final TextField xTF = new TextField();
        xTF.setMaxWidth(50);
        xTF.setAlignment(Pos.BASELINE_CENTER);
        final Label commaLabel = new Label(" , ");
        final TextField yTF = new TextField();
        yTF.setMaxWidth(50);
        yTF.setAlignment(Pos.BASELINE_CENTER);
        final HBox coordsBox = new HBox(xTF, commaLabel, yTF);
        coordsBox.setAlignment(Pos.CENTER_LEFT);
        grid.addRow(1, coordsLabel, coordsBox);

        final Label facingLabel = new Label("Facing");
        final MenuButton facingMB = new MenuButton();
        final List<MenuItem> facings = Arrays.stream(SaveGame.Facing.values())
                .map(SaveGame.Facing::toString).map(MenuItem::new).toList();
        facings.forEach(mi -> mi.setOnAction(ev -> facingMB.setText(mi.getText())));
        facingMB.getItems().addAll(facings);
        grid.addRow(2, facingLabel, facingMB);

        this.locationFields = new LocationFields(levelTF, xTF, yTF, facingMB);

        return grid;
    }

    private Node buildPlayerTab() {
        final GridPane grid = new GridPane();
        grid.getStyleClass().add("player-grid");

        int row = 0;

        final HBox attributesSection = new HBox(new Label("Attributes"));
        attributesSection.getStyleClass().add("section-header");
        grid.add(attributesSection, 0, 0);
        GridPane.setColumnSpan(attributesSection, 2);

        final Label nameLabel = new Label("Name");
        grid.add(nameLabel, 0, 1);
        final TextField nameTF = new TextField();
        nameTF.setMaxWidth(200);
        grid.add(nameTF, 1, 1);

        row = 2;

        final Label raceLabel = new Label("Race");
        final TextField raceTF = new TextField();
        raceTF.setMaxWidth(150);
        grid.addRow(row++, raceLabel, raceTF);

        final Label professionLabel = new Label("Class");
        final MenuButton professionMB = new MenuButton();
        final List<MenuItem> facings = Arrays.stream(Profession.values())
                .map(Profession::toString).map(MenuItem::new).toList();
        facings.forEach(mi -> mi.setOnAction(ev -> professionMB.setText(mi.getText())));
        professionMB.getItems().addAll(facings);
        grid.addRow(row++, professionLabel, professionMB);

        final Label levelLabel = new Label("Level");
        final TextField levelTF = new TextField();
        levelTF.setMaxWidth(50);
        grid.addRow(row++, levelLabel, levelTF);

        final Label strLabel = new Label("STR");
        final TextField strTF = new TextField();
        strTF.setMaxWidth(50);
        grid.addRow(row++, strLabel, strTF);

        final Label intLabel = new Label("INT");
        final TextField intTF = new TextField();
        intTF.setMaxWidth(50);
        grid.addRow(row++, intLabel, intTF);

        final Label dexLabel = new Label("DEX");
        final TextField dexTF = new TextField();
        dexTF.setMaxWidth(50);
        grid.addRow(row++, dexLabel, dexTF);

        final Label conLabel = new Label("CON");
        final TextField conTF = new TextField();
        conTF.setMaxWidth(50);
        grid.addRow(row++, conLabel, conTF);

        final Label lukLabel = new Label("LUK");
        final TextField lukTF = new TextField();
        lukTF.setMaxWidth(50);
        grid.addRow(row++, lukLabel, lukTF);

        final Label healthLabel = new Label("Health");
        final TextField healthCurTF = new TextField();
        healthCurTF.setMaxWidth(50);
        final TextField healthMaxTF = new TextField();
        healthMaxTF.setMaxWidth(50);
        final Label healthSepLabel = new Label(" / ");
        final HBox healthBox = new HBox(healthCurTF, healthSepLabel, healthMaxTF);
        healthBox.setAlignment(Pos.CENTER_LEFT);
        grid.addRow(row++, healthLabel, healthBox);

        final Label manaLabel = new Label("Mana");
        final TextField manaCurTF = new TextField();
        manaCurTF.setMaxWidth(50);
        final TextField manaMaxTF = new TextField();
        manaMaxTF.setMaxWidth(50);
        final Label manaSepLabel = new Label(" / ");
        final HBox manaBox = new HBox(manaCurTF, manaSepLabel, manaMaxTF);
        manaBox.setAlignment(Pos.CENTER_LEFT);
        grid.addRow(row++, manaLabel, manaBox);

        final Label phyLabel = new Label("Phy. Resist");
        final TextField phyTF = new TextField();
        phyTF.setMaxWidth(50);
        final Label phyUnit = new Label(" %");
        final HBox phyBox = new HBox(phyTF, phyUnit);
        phyBox.setAlignment(Pos.CENTER_LEFT);
        grid.addRow(row++, phyLabel, phyBox);

        final Label magLabel = new Label("Mag. Resist");
        final TextField magTF = new TextField();
        magTF.setMaxWidth(50);
        final Label magUnit = new Label(" %");
        final HBox magBox = new HBox(magTF, magUnit);
        magBox.setAlignment(Pos.CENTER_LEFT);
        grid.addRow(row++, magLabel, magBox);

        final Label xpLabel = new Label("Experience");
        final TextField xpTF = new TextField();
        xpTF.setMaxWidth(100);
        grid.addRow(row++, xpLabel, xpTF);

        final Label dracosLabel = new Label("Dracos");
        final TextField dracosTF = new TextField();
        dracosTF.setMaxWidth(100);
        final Label dracosUnit = new Label("$ ");
        final HBox dracosBox = new HBox(dracosUnit, dracosTF);
        dracosBox.setAlignment(Pos.CENTER_LEFT);
        grid.addRow(row++, dracosLabel, dracosBox);

        // ******

        final HBox inventorySection = new HBox(new Label("Inventory"));
        inventorySection.getStyleClass().add("section-header");
        grid.add(inventorySection, 2, 0);
        GridPane.setColumnSpan(inventorySection, 2);

        final List<Button> inventoryButtons = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            final Button inventoryButton = new Button("—");
            inventoryButtons.add(inventoryButton);
            int x, y;
            if (i < 6) {
                x = 2;
                y = i + 1;
            } else {
                x = 3;
                y = i - 5;
            }
            grid.add(inventoryButton, x, y);
        }

        // ******

        final HBox equipmentSection = new HBox(new Label("Equipment"));
        equipmentSection.getStyleClass().add("section-header");
        grid.add(equipmentSection, 4, 0);
        GridPane.setColumnSpan(equipmentSection, 2);

        row = 1;

        final List<Button> equipmentButtons = new ArrayList<>();
        for (String label : List.of("Left Hand", "Right Hand", "Body Armor", "Hands", "Feet", "Head", "Belt")) {
            final Label slotLabel = new Label(label);
            grid.add(slotLabel, 4, row);
            final Button slotButton = new Button();
            slotButton.setText("—");
            equipmentButtons.add(slotButton);
            grid.add(slotButton, 5, row);
            row++;
        }

        this.playerFields.add(new PlayerFields(nameTF, raceTF, professionMB, levelTF, strTF, intTF, dexTF, conTF, lukTF,
                healthCurTF, healthMaxTF, manaCurTF, manaMaxTF, phyTF, magTF, xpTF, dracosTF, inventoryButtons, equipmentButtons));

        return grid;
    }

    private record LocationFields(TextField level, TextField x, TextField y, MenuButton facing) {
        public void bind(SaveGame data) {
            facing.textProperty().bindBidirectional(data.facingProperty(), EnumFormat.getInstance(SaveGame.Facing.class));
            x.textProperty().bindBidirectional(data.xProperty(), NumberFormat.getIntegerInstance());
            y.textProperty().bindBidirectional(data.yProperty(), NumberFormat.getIntegerInstance());
            level.textProperty().bindBidirectional(data.dungeonLevelProperty(), NumberFormat.getIntegerInstance());
        }

        public void unbind(SaveGame data) {
            facing.textProperty().unbindBidirectional(data.facingProperty());
            x.textProperty().unbindBidirectional(data.xProperty());
            y.textProperty().unbindBidirectional(data.yProperty());
            level.textProperty().unbindBidirectional(data.dungeonLevelProperty());
        }
    }

    private static final StringConverter<String> capitalizer = new StringConverter<>() {
        @Override
        public String toString(String in) {
            return FileUtils.reformat(in);
        }

        @Override
        public String fromString(String value) {
            return value.toLowerCase();
        }
    };

    private record PlayerFields(TextField name, TextField race, MenuButton profession, TextField level,
                                TextField strength, TextField intelligence, TextField dexterity, TextField constitution,
                                TextField luck,
                                TextField healthCur, TextField healthMax, TextField manaCur, TextField manaMax,
                                TextField phyResist, TextField magResist, TextField experience, TextField dracos,
                                List<Button> inventoryButtons, List<Button> equipmentButtons) {
        public void bind(Player player) {
            name.textProperty().bindBidirectional(player.nameProperty(), capitalizer);
            race.textProperty().bindBidirectional(player.raceProperty(), capitalizer);
            profession.textProperty().bindBidirectional(player.professionProperty(), EnumFormat.getInstance(Profession.class));
            level.textProperty().bindBidirectional(player.levelProperty(), NumberFormat.getIntegerInstance());
            strength.textProperty().bindBidirectional(player.strengthProperty(), NumberFormat.getIntegerInstance());
            intelligence.textProperty().bindBidirectional(player.intelligenceProperty(), NumberFormat.getIntegerInstance());
            dexterity.textProperty().bindBidirectional(player.dexterityProperty(), NumberFormat.getIntegerInstance());
            constitution.textProperty().bindBidirectional(player.constitutionProperty(), NumberFormat.getIntegerInstance());
            luck.textProperty().bindBidirectional(player.luckProperty(), NumberFormat.getIntegerInstance());
            final var healthProperties = player.healthProperties();
            healthCur.textProperty().bindBidirectional(healthProperties.getKey(), NumberFormat.getIntegerInstance());
            healthMax.textProperty().bindBidirectional(healthProperties.getValue(), NumberFormat.getIntegerInstance());
            final var manaProperties = player.manaProperties();
            manaCur.textProperty().bindBidirectional(manaProperties.getKey(), NumberFormat.getIntegerInstance());
            manaMax.textProperty().bindBidirectional(manaProperties.getValue(), NumberFormat.getIntegerInstance());
            phyResist.textProperty().bindBidirectional(player.physicalResistProperty(), NumberFormat.getIntegerInstance());
            magResist.textProperty().bindBidirectional(player.magicalResistProperty(), NumberFormat.getIntegerInstance());
            experience.textProperty().bindBidirectional(player.experienceProperty(), NumberFormat.getIntegerInstance());
            dracos.textProperty().bindBidirectional(player.dracosProperty(), NumberFormat.getIntegerInstance());

            /* TODO:
                Implement a clipboard metaphor for items
                Clicking an item button opens a new tab to edit the item (presents the fields in a grid view, etc)
                Column 3 is a "<-" ("paste") button and column 4 is "copied" item data
                From the Items tab you can click on some button to "copy" item data into the buffer
             */

            final ObservableList<Item> inventory = player.inventory();
            for (int i = 0; i < 12; i++) {
                final Item item = inventory.get(i);
                if (Objects.isNull(item)) continue;
                inventoryButtons.get(i).setText(FileUtils.reformat(item.name));
            }

            final ObservableList<Item> equipment = player.equipment();
            for (int i = 0; i < 7; i++) {
                final Item item = equipment.get(i);
                if (Objects.isNull(item)) continue;
                equipmentButtons.get(i).setText(FileUtils.reformat(item.name));
            }
        }

        public void unbind(Player player) {
            name.textProperty().unbindBidirectional(player.nameProperty());
            race.textProperty().unbindBidirectional(player.raceProperty());
            profession.textProperty().unbindBidirectional(player.professionProperty());
            level.textProperty().unbindBidirectional(player.levelProperty());
            strength.textProperty().unbindBidirectional(player.strengthProperty());
            intelligence.textProperty().unbindBidirectional(player.intelligenceProperty());
            dexterity.textProperty().unbindBidirectional(player.dexterityProperty());
            constitution.textProperty().unbindBidirectional(player.constitutionProperty());
            luck.textProperty().unbindBidirectional(player.luckProperty());
            final var healthProperties = player.healthProperties();
            healthCur.textProperty().unbindBidirectional(healthProperties.getKey());
            healthMax.textProperty().unbindBidirectional(healthProperties.getValue());
            final var manaProperties = player.manaProperties();
            manaCur.textProperty().unbindBidirectional(manaProperties.getKey());
            manaMax.textProperty().unbindBidirectional(manaProperties.getValue());
            phyResist.textProperty().unbindBidirectional(player.physicalResistProperty());
            magResist.textProperty().unbindBidirectional(player.magicalResistProperty());
            experience.textProperty().unbindBidirectional(player.experienceProperty());
            dracos.textProperty().unbindBidirectional(player.dracosProperty());
        }
    }
}
