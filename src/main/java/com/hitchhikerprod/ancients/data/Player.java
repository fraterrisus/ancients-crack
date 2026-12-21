package com.hitchhikerprod.ancients.data;

import com.hitchhikerprod.ancients.util.FileUtils;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.util.Pair;

import java.util.ArrayList;
import java.util.List;

public class Player {
    private final StringProperty name;
    private final StringProperty race;
    private final ObjectProperty<Profession> profession;
    private final IntegerProperty strength;
    private final IntegerProperty intelligence;
    private final IntegerProperty dexterity;
    private final IntegerProperty constitution;
    private final IntegerProperty luck;
    private final IntegerProperty healthCur;
    private final IntegerProperty healthMax;
    private final IntegerProperty manaCur;
    private final IntegerProperty manaMax;
    private final IntegerProperty level;
    private final IntegerProperty physicalResist;
    private final IntegerProperty magicalResist;
    private final IntegerProperty experience;
    private final IntegerProperty dracos;
    private final ObservableList<Item> inventory;
    private final ObservableList<Item> equipment;

    private Player(String name, String race, Profession profession,
                   int strength, int intelligence, int dexterity, int constitution, int luck,
                   int healthCur, int healthMax, int manaCur, int manaMax,
                   int level, int physicalResist, int magicalResist, int experience, int dracos,
                   List<Item> inventory, List<Item> equipment) {
        this.name = new SimpleStringProperty(name);
        this.race = new SimpleStringProperty(race);
        this.profession = new SimpleObjectProperty<>(profession);
        this.strength = new SimpleIntegerProperty(strength);
        this.intelligence = new SimpleIntegerProperty(intelligence);
        this.dexterity = new SimpleIntegerProperty(dexterity);
        this.constitution = new SimpleIntegerProperty(constitution);
        this.luck = new SimpleIntegerProperty(luck);
        this.healthCur = new SimpleIntegerProperty(healthCur);
        this.healthMax = new SimpleIntegerProperty(healthMax);
        this.manaCur = new SimpleIntegerProperty(manaCur);
        this.manaMax = new SimpleIntegerProperty(manaMax);
        this.level = new SimpleIntegerProperty(level);
        this.physicalResist = new SimpleIntegerProperty(physicalResist);
        this.magicalResist = new SimpleIntegerProperty(magicalResist);
        this.experience = new SimpleIntegerProperty(experience);
        this.dracos = new SimpleIntegerProperty(dracos);
        this.inventory = FXCollections.observableList(inventory);
        this.equipment = FXCollections.observableList(equipment);
    }

    public StringProperty nameProperty() {
        return this.name;
    }

    public StringProperty raceProperty() {
        return this.race;
    }

    public IntegerProperty levelProperty() {
        return this.level;
    }

    public ObjectProperty<Profession> professionProperty() {
        return this.profession;
    }

    public IntegerProperty strengthProperty() {
        return this.strength;
    }

    public IntegerProperty intelligenceProperty() {
        return this.intelligence;
    }

    public IntegerProperty dexterityProperty() {
        return this.dexterity;
    }

    public IntegerProperty constitutionProperty() {
        return this.constitution;
    }

    public IntegerProperty luckProperty() {
        return this.luck;
    }

    public Pair<IntegerProperty, IntegerProperty> healthProperties() {
        return new Pair<>(healthCur, healthMax);
    }

    public Pair<IntegerProperty, IntegerProperty> manaProperties() {
        return new Pair<>(manaCur, manaMax);
    }

    public IntegerProperty physicalResistProperty() {
        return this.physicalResist;
    }

    public IntegerProperty magicalResistProperty() {
        return this.magicalResist;
    }

    public IntegerProperty experienceProperty() {
        return this.experience;
    }

    public IntegerProperty dracosProperty() {
        return this.dracos;
    }

    public ObservableList<Item> inventory() {
        return this.inventory;
    }

    public ObservableList<Item> equipment() {
        return this.equipment;
    }
    
    public static Player from(byte[] data, int offset) {
        final StringBuilder nameBuilder = new StringBuilder();
        for (int i = 0; i < 9; i++) {
            if (data[offset + i] == 0) break;
            nameBuilder.appendCodePoint(data[offset + i]);
        }

        final StringBuilder raceBuilder = new StringBuilder();
        for (int i = 0; i < 9; i++) {
            if (data[offset + 0xa + i] == 0) break;
            raceBuilder.appendCodePoint(data[offset + 0xa + i]);
        }

        final Profession profession = Profession.ofIndex(FileUtils.readWord(data, offset + 0x016));

        final int strength = FileUtils.readWord(data, offset + 0x018);
        final int intelligence = FileUtils.readWord(data, offset + 0x01a);
        final int dexterity = FileUtils.readWord(data, offset + 0x1c);
        final int constitution = FileUtils.readWord(data, offset + 0x1e);
        final int luck = FileUtils.readWord(data, offset + 0x20);

        final int healthCur = FileUtils.readWord(data, offset + 0x22);
        final int healthMax = FileUtils.readWord(data, offset + 0x24);
        final int manaCur = FileUtils.readWord(data, offset + 0x26);
        final int manaMax = FileUtils.readWord(data, offset + 0x28);
        final int level = FileUtils.readWord(data, offset + 0x2a);
        final int physicalResist = FileUtils.readWord(data, offset + 0x2c);
        final int magicalResist = FileUtils.readWord(data, offset + 0x2e);

        final int experience = FileUtils.readWord(data, offset + 0x34);

        final int dracos = FileUtils.readWord(data, offset + 0x38);

        final List<Item> inventory = new ArrayList<>();
        final List<Item> equipment = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            inventory.add(Item.from(data, offset + 0x3a + (0x20 * i)));
        }
        for (int i = 0; i < 7; i++) {
            equipment.add(Item.from(data, offset + 0x1ba + (0x20 * i)));
        }

        return new Player(
                nameBuilder.toString(),
                raceBuilder.toString(),
                profession,
                strength,
                intelligence,
                dexterity,
                constitution,
                luck,
                healthCur, healthMax,
                manaCur, manaMax,
                level,
                physicalResist, magicalResist,
                experience,
                dracos,
                inventory, equipment
        );
    }

    @Override
    public String toString() {
        return FileUtils.reformat(this.name.get()) + ", " + this.race.get() + " " + this.profession.get() + " " +
                this.level.get() + ", STR" + strength.get() + " DEX" + dexterity.get() + " CON" + constitution.get() +
                " INT" + intelligence.get() + " LUK" + luck.get();
    }
}
