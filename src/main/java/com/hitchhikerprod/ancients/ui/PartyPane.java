package com.hitchhikerprod.ancients.ui;

import com.hitchhikerprod.ancients.AncientsApp;
import com.hitchhikerprod.ancients.data.Item;
import com.hitchhikerprod.ancients.data.Player;
import com.hitchhikerprod.ancients.data.Profession;
import com.hitchhikerprod.ancients.data.SaveGame;
import com.hitchhikerprod.ancients.tasks.LoadPartyDataTask;
import com.hitchhikerprod.ancients.util.AppPreferences;
import com.hitchhikerprod.ancients.util.Clipboard;
import com.hitchhikerprod.ancients.util.Clippable;
import com.hitchhikerprod.ancients.util.FileUtils;
import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.StringBinding;
import javafx.beans.property.IntegerProperty;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class PartyPane extends AbstractPane<PartyPane.PartyData> {
    public record PartyData(SaveGame saveGame, Map<Integer, Image> portraits, List<Integer> portraitIds) {}

    private static final List<String> EQUIPMENT_SLOTS =
            List.of("Left Hand", "Right Hand", "Body Armor", "Hands", "Feet", "Head", "Belt");

    private TabPane tabPane;

    private PartyData data;
    private LocationFields locationFields;
    private final List<PlayerFields> playerFields;
    private ItemFields itemFields;
    private ItemClipFields clipFields;

    public PartyPane(AncientsApp app) {
        playerFields = new ArrayList<>();
        super(app);

        Clipboard.bufferProperty().addListener((obs, oVal, nVal) -> updateClipboard(nVal));
    }

    @Override
    protected Task<PartyData> getTask(String path) {
        if (Objects.nonNull(this.data)) {
            locationFields.unbind(this.data.saveGame);
            for (int i = 0; i < 4; i++) {
                playerFields.get(i).unbind(this.data.saveGame.players().get(i));
            }
        }
        return new LoadPartyDataTask(path);
    }

    @Override
    protected void loadData(PartyData data) {
        this.data = data;

        final ObservableList<Tab> tabs = tabPane.getTabs();
        final ObservableList<Player> players = this.data.saveGame.players();
        for (int i = 0; i < 4; i++) {
            final Tab tab = tabs.get(i + 1);
            tab.setText(FileUtils.reformat(players.get(i).nameProperty().get()));
            // tab.setGraphic(new ImageView(data.portraits.get(players.get(i).portraitProperty().get())));
        }

        locationFields.bind(this.data.saveGame);
        for (int i = 0; i < 4; i++) {
            final Player player = this.data.saveGame.players().get(i);
            final PlayerFields fields = playerFields.get(i);
            fields.bind(player);
            for (int j = 0; j < 12; j++) {
                final int itemId = j;
                final Item item = player.inventory().get(j);
                final Button button = fields.inventoryButtons.get(j);
                button.setOnAction((_) -> editItem(player, String.format("Backpack #%d", itemId + 1), item));
            }
            for (int j = 0; j < EQUIPMENT_SLOTS.size(); j++) {
                final int itemId = j;
                final Item item = player.equipment().get(j);
                final Button button = fields.equipmentButtons.get(j);
                button.setOnAction((_) -> editItem(player, EQUIPMENT_SLOTS.get(itemId), item));
            }
        }
    }

    @Override
    protected Node build() {
        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.ALL_TABS);
        tabPane.setSide(Side.TOP);

        final ObservableList<Tab> tabs = tabPane.getTabs();
        final Tab locationTab = new Tab("Location", buildLocationTab());
        locationTab.setClosable(false);
        tabs.add(locationTab);
        for (int i = 0; i < 4; i++) {
            final Tab tab = new Tab("Player " + (i + 1), buildPlayerTab());
            tab.setClosable(false);
            tabs.add(tab);
        }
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

        final Button saveButton = new Button();
        final Label saveLabel = new Label("Write party to disk");
        saveLabel.setTooltip(new Tooltip("SAVEGAME.DTA.out"));
        saveButton.setGraphic(saveLabel);
        saveButton.setOnAction((_) -> {
            final String path = AppPreferences.getInstance().gameDataPathProperty().get();
            try (final RandomAccessFile f = new RandomAccessFile(path + "/SAVEGAME.DTA.out", "rw")) {
                this.data.saveGame.export(f);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
        grid.add(saveButton, 1, 4);

        this.locationFields = new LocationFields(levelTF, xTF, yTF, facingMB);

        return grid;
    }

    private void openItemTab() {
        final ObservableList<Tab> tabs = tabPane.getTabs();
        final Tab itemTab = tabs.stream()
                .filter(t -> t.getText().equalsIgnoreCase("Edit Item"))
                .findFirst()
                .orElseGet(() -> {
                    final Tab newItemTab = new Tab("Edit Item");
                    newItemTab.setContent(buildItemTab());
                    newItemTab.setClosable(true);
                    tabs.add(newItemTab);
                    return newItemTab;
                });
        tabPane.getSelectionModel().select(itemTab);
    }

    private void editItem(Player player, String slot, Item item) {
        if (Objects.nonNull(this.itemFields)) this.itemFields.unbind();
        openItemTab();
        this.itemFields.bind(player, slot, item);
    }

    private Node buildItemTab() {
        final GridPane grid = new GridPane();
        grid.setId("item-grid");

        int row = 0;

        final Label playerLabel = new Label("Player");
        final Label playerName = new Label();
        grid.addRow(row++, playerLabel, playerName);

        final Label slotLabel = new Label("Slot");
        final Label slotName = new Label();
        grid.addRow(row, slotLabel, slotName);

        final Label clipboardLabel = new Label("Clipboard");
        clipboardLabel.getStyleClass().add("italic");
        grid.add(clipboardLabel, 3, row++);

        final Label valueLabel = new Label("Value");
        final TextField valueTF = new TextField();
        valueTF.setPrefWidth(100);
        grid.addRow(row, valueLabel, valueTF);

        final Label clipValue = new Label();
        grid.add(clipValue, 3, row++);

        final Label nameLabel = new Label("Name");
        final TextField nameTF = new TextField();
        nameTF.setPrefWidth(200);
        grid.addRow(row, nameLabel, nameTF);

        final Label clipName = new Label();
        grid.add(clipName, 3, row++);

        final Label countLabel = new Label("Count");
        final TextField countTF = new TextField();
        countTF.setPrefWidth(100);
        grid.addRow(row, countLabel, countTF);

        final Label clipCount = new Label();
        grid.add(clipCount, 3, row++);

        final Label typeLabel = new Label("Type");
        final MenuButton typeMB = new MenuButton();
        final List<MenuItem> facings = Arrays.stream(Item.Type.values())
                .map(Item.Type::toString).map(MenuItem::new).toList();
        facings.forEach(mi -> mi.setOnAction(ev -> typeMB.setText(mi.getText())));
        typeMB.getItems().addAll(facings);
        grid.addRow(row, typeLabel, typeMB);

        final Label clipType = new Label();
        grid.add(clipType, 3, row++);

        final Label powerLabel = new Label("Power");
        final TextField powerTF = new TextField();
        powerTF.setPrefWidth(100);
        grid.addRow(row, powerLabel, powerTF);

        final Label clipPower = new Label();
        grid.add(clipPower, 3, row++);

        // TODO: add checkboxes for Used and Slot

        this.itemFields = new ItemFields(playerName, slotName, valueTF, nameTF, countTF, typeMB, powerTF);
        this.clipFields = new ItemClipFields(clipValue, clipName, clipCount, clipType, clipPower);
        Clipboard.get().ifPresent(this::updateClipboard);

        final Button copyButton = new Button("Copy >");
        copyButton.setMaxWidth(Double.MAX_VALUE);
        copyButton.setOnAction(this::itemToClipboard);
        grid.add(copyButton, 2, 3);

        final Button pasteButton = new Button("< Paste");
        pasteButton.setMaxWidth(Double.MAX_VALUE);
        pasteButton.setOnAction(this::clipboardToItem);
        grid.add(pasteButton, 2, 4);

        final Button eraseButton = new Button("< Clear");
        eraseButton.setMaxWidth(Double.MAX_VALUE);
        eraseButton.setOnAction(this::eraseItem);
        grid.add(eraseButton, 2, 5);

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
            final Button inventoryButton = new Button();
            inventoryButton.setMaxWidth(Double.MAX_VALUE);
            inventoryButtons.add(inventoryButton);
            final int x, y;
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

        final HBox portraitSection = new HBox(new Label("Portrait"));
        portraitSection.getStyleClass().add("section-header");
        grid.add(portraitSection, 2, 8);
        GridPane.setColumnSpan(portraitSection, 2);        
        
        final ImageView portraitView = new ImageView();
        final Button prevPortraitButton = new Button("<");
        final Button nextPortraitButton = new Button(">");
        final HBox portraitBox = new HBox(prevPortraitButton, portraitView, nextPortraitButton);
        portraitBox.setAlignment(Pos.CENTER_LEFT);
        GridPane.setColumnSpan(portraitBox, 2);
        GridPane.setRowSpan(portraitBox, 4);
        grid.add(portraitBox, 2, 9);

        // ******

        final HBox equipmentSection = new HBox(new Label("Equipment"));
        equipmentSection.getStyleClass().add("section-header");
        grid.add(equipmentSection, 4, 0);
        GridPane.setColumnSpan(equipmentSection, 2);

        row = 1;

        final List<Button> equipmentButtons = new ArrayList<>();
        for (String label : EQUIPMENT_SLOTS) {
            final Label slotLabel = new Label(label);
            grid.add(slotLabel, 4, row);
            final Button slotButton = new Button();
            slotButton.setMaxWidth(Double.MAX_VALUE);
            equipmentButtons.add(slotButton);
            grid.add(slotButton, 5, row);
            row++;
        }

        this.playerFields.add(new PlayerFields(nameTF, raceTF, professionMB, levelTF, strTF, intTF, dexTF, conTF, lukTF,
                healthCurTF, healthMaxTF, manaCurTF, manaMaxTF, phyTF, magTF, xpTF, dracosTF,
                inventoryButtons, equipmentButtons, portraitView, prevPortraitButton, nextPortraitButton));

        return grid;
    }

    private void updateClipboard(Clippable nVal) {
        if (Objects.isNull(clipFields)) return;
        clipFields.unbind();
        if (nVal instanceof Item nItem) clipFields.bind(nItem);
    }

    private void itemToClipboard(ActionEvent unused) {
        Clipboard.put(new Item(this.itemFields.boundItem));
    }

    private void clipboardToItem(ActionEvent unused) {
        Clipboard.get().ifPresent(clip -> {
            if (clip instanceof Item clipItem)
                this.itemFields.boundItem.copy(clipItem);
        });
    }

    private void eraseItem(ActionEvent unused) {
        this.itemFields.boundItem.copy(Item.EMPTY);
    }

    private record LocationFields(TextField level, TextField x, TextField y, MenuButton facing) {
        public void bind(SaveGame data) {
            facing.textProperty().bindBidirectional(data.facingProperty(), enumConverter(SaveGame.Facing.class));
            x.textProperty().bindBidirectional(data.xProperty(), integerConverter);
            y.textProperty().bindBidirectional(data.yProperty(), integerConverter);
            level.textProperty().bindBidirectional(data.dungeonLevelProperty(), integerConverter);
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

    private static final StringConverter<Number> integerConverter = new StringConverter<>() {
        @Override
        public String toString(Number in) {
            return String.format("%d", in.intValue());
        }

        @Override
        public Number fromString(String value) {
            return Integer.parseInt(value);
        }
    };

    private static final StringConverter<Number> minusOne = new StringConverter<>() {
        @Override
        public String toString(Number in) {
            return String.format("%d", in.intValue() + 1);
        }

        @Override
        public Number fromString(String value) {
            return Integer.parseInt(value) - 1;
        }
    };

    private static <T extends Enum<T>> StringConverter<T> enumConverter(Class<T> enumType) {
        return new StringConverter<>() {
            @Override
            public String toString(T object) {
                return object.name();
            }

            @Override
            public T fromString(String string) {
                return Enum.valueOf(enumType, string);
            }
        };
    }

    private final class PlayerFields {
        private final TextField name;
        private final TextField race;
        private final MenuButton profession;
        private final TextField level;
        private final TextField strength;
        private final TextField intelligence;
        private final TextField dexterity;
        private final TextField constitution;
        private final TextField luck;
        private final TextField healthCur;
        private final TextField healthMax;
        private final TextField manaCur;
        private final TextField manaMax;
        private final TextField phyResist;
        private final TextField magResist;
        private final TextField experience;
        private final TextField dracos;
        private final List<Button> inventoryButtons;
        private final List<Button> equipmentButtons;
        private final ImageView portrait;
        private final Button prevPortrait;
        private final Button nextPortrait;

        private PlayerFields(TextField name, TextField race, MenuButton profession, TextField level,
                             TextField strength, TextField intelligence, TextField dexterity, TextField constitution,
                             TextField luck,
                             TextField healthCur, TextField healthMax, TextField manaCur, TextField manaMax,
                             TextField phyResist, TextField magResist, TextField experience, TextField dracos,
                             List<Button> inventoryButtons, List<Button> equipmentButtons,
                             ImageView portrait, Button prevPortrait, Button nextPortrait) {
            this.name = name;
            this.race = race;
            this.profession = profession;
            this.level = level;
            this.strength = strength;
            this.intelligence = intelligence;
            this.dexterity = dexterity;
            this.constitution = constitution;
            this.luck = luck;
            this.healthCur = healthCur;
            this.healthMax = healthMax;
            this.manaCur = manaCur;
            this.manaMax = manaMax;
            this.phyResist = phyResist;
            this.magResist = magResist;
            this.experience = experience;
            this.dracos = dracos;
            this.inventoryButtons = inventoryButtons;
            this.equipmentButtons = equipmentButtons;
            this.portrait = portrait;
            this.prevPortrait = prevPortrait;
            this.nextPortrait = nextPortrait;
        }

        private void portraitChangeListener(Observable obs, Number oVal, Number nVal) {
            final Image image = data.portraits.get(nVal.intValue());
            this.portrait.setImage(image);
            this.portrait.setFitWidth(image.getWidth() * 3);
            this.portrait.setPreserveRatio(true);
            this.portrait.setSmooth(true);
        }

        private EventHandler<ActionEvent> prevPortraitHandler(Player player) {
            return (_) -> {
                final IntegerProperty property = player.portraitProperty();
                int index = data.portraitIds.indexOf(property.get());

                // Rotate, but skip index 0 (dead player portrait)
                if (index == -1) index = 1;
                else if (index <= 1) index = data.portraitIds.size() - 1;
                else index = index - 1;

                property.set(data.portraitIds.get(index));
            };
        }

        private EventHandler<ActionEvent> nextPortraitHandler(Player player) {
            return (_) -> {
                final IntegerProperty property = player.portraitProperty();
                int index = data.portraitIds.indexOf(property.get());

                // Rotate, but skip index 0 (dead player portrait)
                if (index == -1) index = 0;
                else index = index + 1;
                if (index == data.portraitIds.size()) index = 1;

                property.set(data.portraitIds.get(index));
            };
        }

        public void bind(Player player) {
            name.textProperty().bindBidirectional(player.nameProperty(), capitalizer);
            race.textProperty().bindBidirectional(player.raceProperty(), capitalizer);
            profession.textProperty().bindBidirectional(player.professionProperty(), enumConverter(Profession.class));
            level.textProperty().bindBidirectional(player.levelProperty(), integerConverter);
            strength.textProperty().bindBidirectional(player.strengthProperty(), integerConverter);
            intelligence.textProperty().bindBidirectional(player.intelligenceProperty(), integerConverter);
            dexterity.textProperty().bindBidirectional(player.dexterityProperty(), integerConverter);
            constitution.textProperty().bindBidirectional(player.constitutionProperty(), integerConverter);
            luck.textProperty().bindBidirectional(player.luckProperty(), integerConverter);
            final var healthProperties = player.healthProperties();
            healthCur.textProperty().bindBidirectional(healthProperties.getKey(), integerConverter);
            healthMax.textProperty().bindBidirectional(healthProperties.getValue(), integerConverter);
            final var manaProperties = player.manaProperties();
            manaCur.textProperty().bindBidirectional(manaProperties.getKey(), integerConverter);
            manaMax.textProperty().bindBidirectional(manaProperties.getValue(), integerConverter);
            phyResist.textProperty().bindBidirectional(player.physicalResistProperty(), integerConverter);
            magResist.textProperty().bindBidirectional(player.magicalResistProperty(), integerConverter);
            experience.textProperty().bindBidirectional(player.experienceProperty(), integerConverter);
            dracos.textProperty().bindBidirectional(player.dracosProperty(), integerConverter);

            final ObservableList<Item> inventory = player.inventory();
            for (int i = 0; i < 12; i++) {
                final Item item = inventory.get(i);
                final Button button = inventoryButtons.get(i);
                final StringBinding stringBinding = Bindings.createStringBinding(
                        () -> FileUtils.reformat(item.nameProperty().get()), item.nameProperty());
                button.textProperty().bind(stringBinding);
            }

            final ObservableList<Item> equipment = player.equipment();
            for (int i = 0; i < 7; i++) {
                final Item item = equipment.get(i);
                final Button button = equipmentButtons.get(i);
                final StringBinding stringBinding = Bindings.createStringBinding(
                        () -> FileUtils.reformat(item.nameProperty().get()), item.nameProperty());
                button.textProperty().bind(stringBinding);
            }

            player.portraitProperty().addListener(this::portraitChangeListener);
            portraitChangeListener(null, null, player.portraitProperty().get());
            prevPortrait.setOnAction(prevPortraitHandler(player));
            nextPortrait.setOnAction(nextPortraitHandler(player));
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
            inventoryButtons.forEach(b -> b.textProperty().unbind());
            equipmentButtons.forEach(b -> b.textProperty().unbind());
            player.portraitProperty().removeListener(this::portraitChangeListener);
            prevPortrait.setOnAction(null);
            nextPortrait.setOnAction(null);
        }
    }

    private static final class ItemFields {
        private final Label playerName;
        private final Label slotName;
        private final TextField value;
        private final TextField name;
        private final TextField count;
        private final MenuButton type;
        private final TextField power;

        private ItemFields(Label playerName, Label slotName, TextField value, TextField name, TextField count,
                           MenuButton type, TextField power) {
            this.playerName = playerName;
            this.slotName = slotName;
            this.value = value;
            this.name = name;
            this.count = count;
            this.type = type;
            this.power = power;
        }

        private Item boundItem;

        public void bind(Player player, String slot, Item item) {
            this.boundItem = item;
            this.playerName.setText(FileUtils.reformat(player.nameProperty().get()));
            this.slotName.setText(slot);
            this.value.textProperty().bindBidirectional(item.valueProperty(), integerConverter);
            this.name.textProperty().bindBidirectional(item.nameProperty(), capitalizer);
            Bindings.bindBidirectional(this.count.textProperty(), item.countProperty(), minusOne);
            this.type.textProperty().bindBidirectional(item.typeProperty(), enumConverter(Item.Type.class));
            this.power.textProperty().bindBidirectional(item.powerProperty(), integerConverter);
        }

        public void unbind() {
            this.playerName.setText(null);
            this.slotName.setText(null);
            this.value.textProperty().unbindBidirectional(boundItem.valueProperty());
            this.name.textProperty().unbindBidirectional(boundItem.nameProperty());
            this.count.textProperty().unbindBidirectional(boundItem.countProperty());
            this.type.textProperty().unbindBidirectional(boundItem.typeProperty());
            this.power.textProperty().unbindBidirectional(boundItem.powerProperty());
            this.boundItem = null;
        }
    }

    private record ItemClipFields(Label value, Label name, Label count, Label type, Label power) {
        public void bind(Item item) {
            this.value.textProperty().bind(Bindings.format("%d", item.valueProperty()));
            this.name.textProperty().bind(
                    Bindings.createStringBinding(() -> FileUtils.reformat(item.nameProperty().get()),
                            item.nameProperty()));
            this.count.textProperty().bind(
                    Bindings.createStringBinding(() -> String.format("%d", item.countProperty().get() + 1),
                            item.countProperty()));
            this.type.textProperty().bind(
                    Bindings.createStringBinding(() -> item.typeProperty().get().name(), item.typeProperty()));
            this.power.textProperty().bind(Bindings.format("%d", item.powerProperty()));
        }

        public void unbind() {
            this.value.textProperty().unbind();
            this.name.textProperty().unbind();
            this.count.textProperty().unbind();
            this.type.textProperty().unbind();
            this.power.textProperty().unbind();
        }
    }
}
