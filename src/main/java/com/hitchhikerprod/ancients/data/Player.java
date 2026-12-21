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

import java.io.DataOutput;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Player {
    private final StringProperty name;
    private final StringProperty race;
    private final IntegerProperty portraitId;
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
    private final IntegerProperty toHitBonus;
    private final IntegerProperty damageBonus;
    private final IntegerProperty experience;
    private final IntegerProperty dracos;
    private final ObservableList<Item> inventory;
    private final ObservableList<Item> equipment;

    private Player(String name, String race, int portraitId, Profession profession,
                   int strength, int intelligence, int dexterity, int constitution, int luck,
                   int healthCur, int healthMax, int manaCur, int manaMax,
                   int level, int physicalResist, int magicalResist,
                   int toHitBonus, int damageBonus, int experience, int dracos,
                   List<Item> inventory, List<Item> equipment) {
        this.name = new SimpleStringProperty(name);
        this.race = new SimpleStringProperty(race);
        this.portraitId = new SimpleIntegerProperty(portraitId);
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
        this.toHitBonus = new SimpleIntegerProperty(toHitBonus);
        this.damageBonus = new SimpleIntegerProperty(damageBonus);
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
        for (int i = 0; i < 10; i++) {
            if (data[offset + i] == 0) break;
            nameBuilder.appendCodePoint(data[offset + i]);
        }

        final StringBuilder raceBuilder = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            if (data[offset + 0xa + i] == 0) break;
            raceBuilder.appendCodePoint(data[offset + 0xa + i]);
        }

        final int portraitId = FileUtils.readWord(data, offset + 0x012);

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

        final int toHitBonus = FileUtils.readWord(data, offset + 0x30);
        final int damageBonus = FileUtils.readWord(data, offset + 0x32);
        final int experience = FileUtils.readQuad(data, offset + 0x34);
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
                portraitId,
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
                toHitBonus, damageBonus,
                experience, dracos,
                inventory, equipment
        );
    }

    public void export(DataOutput out) throws IOException {
        final byte[] outBytes = new byte[58];
        for (int i = 0; i < 58; i++) outBytes[i] = 0;

        final byte[] nameBytes = this.name.get().toLowerCase().getBytes(StandardCharsets.UTF_8);
        System.arraycopy(nameBytes, 0, outBytes, 0, Integer.min(10, nameBytes.length));

        final byte[] raceBytes = this.race.get().toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8);
        System.arraycopy(raceBytes, 0, outBytes, 10, Integer.min(8, raceBytes.length));

        outBytes[0x012] = (byte) (this.portraitId.get() & 0xff);
        outBytes[0x013] = (byte) ((this.portraitId.get() >> 8) & 0xff);
        outBytes[0x016] = (byte) (this.profession.get().index() & 0xff);
        outBytes[0x018] = (byte) (this.strength.get() & 0xff);
        outBytes[0x01a] = (byte) (this.intelligence.get() & 0xff);
        outBytes[0x01c] = (byte) (this.dexterity.get() & 0xff);
        outBytes[0x01e] = (byte) (this.constitution.get() & 0xff);
        outBytes[0x020] = (byte) (this.luck.get() & 0xff);
        outBytes[0x022] = (byte) (this.healthCur.get() & 0xff);
        outBytes[0x023] = (byte) ((this.healthCur.get() >> 8) & 0xff);
        outBytes[0x024] = (byte) (this.healthMax.get() & 0xff);
        outBytes[0x025] = (byte) ((this.healthMax.get() >> 8) & 0xff);
        outBytes[0x026] = (byte) (this.manaCur.get() & 0xff);
        outBytes[0x027] = (byte) ((this.manaCur.get() >> 8) & 0xff);
        outBytes[0x028] = (byte) (this.manaMax.get() & 0xff);
        outBytes[0x029] = (byte) ((this.manaMax.get() >> 8) & 0xff);
        outBytes[0x02a] = (byte) (this.level.get() & 0xff);
        outBytes[0x02c] = (byte) (this.physicalResist.get() & 0xff);
        outBytes[0x02e] = (byte) (this.magicalResist.get() & 0xff);
        outBytes[0x030] = (byte) (this.toHitBonus.get() & 0xff);
        outBytes[0x032] = (byte) (this.damageBonus.get() & 0xff);
        outBytes[0x034] = (byte) (this.experience.get() & 0xff);
        outBytes[0x035] = (byte) ((this.experience.get() >> 8) & 0xff);
        outBytes[0x036] = (byte) ((this.experience.get() >> 16) & 0xff);
        outBytes[0x037] = (byte) ((this.experience.get() >> 24) & 0xff);
        outBytes[0x038] = (byte) (this.dracos.get() & 0xff);
        outBytes[0x039] = (byte) ((this.dracos.get() >> 8) & 0xff);

        out.write(outBytes);

        for (Item item : this.inventory) item.export(out);
        for (Item item : this.equipment) item.export(out);
    }

    @Override
    public String toString() {
        return FileUtils.reformat(this.name.get()) + ", " + this.race.get() + " " + this.profession.get() + " " +
                this.level.get() + ", STR" + strength.get() + " DEX" + dexterity.get() + " CON" + constitution.get() +
                " INT" + intelligence.get() + " LUK" + luck.get();
    }
}
