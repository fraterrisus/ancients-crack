package com.hitchhikerprod.ancients.data;

import com.hitchhikerprod.ancients.util.FileUtils;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.StringProperty;

public class Player {
    private final String name;
    private final String race;
    private final Profession profession;
    private final int strength;
    private final int intelligence;
    private final int dexterity;
    private final int constitution;
    private final int luck;
    private final int healthCur;
    private final int healthMax;
    private final int manaCur;
    private final int manaMax;
    private final int level;
    private final int physicalResist;
    private final int magicalResist;
    private final int experience;
    private final int dracos;

    private Player(String name, String race, Profession profession,
                   int strength, int intelligence, int dexterity, int constitution, int luck,
                   int healthCur, int healthMax, int manaCur, int manaMax,
                   int level, int physicalResist, int magicalResist, int experience, int dracos) {
        this.name = name;
        this.race = race;
        this.profession = profession;
        this.strength = strength;
        this.intelligence = intelligence;
        this.dexterity = dexterity;
        this.constitution = constitution;
        this.luck = luck;
        this.healthCur = healthCur;
        this.healthMax = healthMax;
        this.manaCur = manaCur;
        this.manaMax = manaMax;
        this.level = level;
        this.physicalResist = physicalResist;
        this.magicalResist = magicalResist;
        this.experience = experience;
        this.dracos = dracos;
    }

    public StringProperty nameProperty() {
        return new ReadOnlyStringWrapper(this.name);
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
                dracos
        );
    }

    @Override
    public String toString() {
        return FileUtils.reformat(this.name) + ", " + this.race + " " + this.profession + " " + this.level +
                ", STR" + strength + " DEX" + dexterity + " CON" + constitution + " INT" + intelligence +
                " LUK" + luck;
    }
}
