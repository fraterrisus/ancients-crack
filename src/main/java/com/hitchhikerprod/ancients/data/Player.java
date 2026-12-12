package com.hitchhikerprod.ancients.data;

import com.hitchhikerprod.ancients.util.FileUtils;

public class Player {
    private final String name;
    private final String race;
    private final int strength;
    private final int intelligence;
    private final int dexterity;
    private final int constitution;
    private final int healthCur;
    private final int healthMax;
    private final int manaCur;
    private final int manaMax;
    private final int level;
    private final int physicalResist;
    private final int magicalResist;
    private final int experience;
    private final int dracos;

    private Player(String name, String race, int strength, int intelligence, int dexterity, int constitution, int healthCur, int healthMax, int manaCur, int manaMax, int level, int physicalResist, int magicalResist, int experience, int dracos) {
        this.name = name;
        this.race = race;
        this.strength = strength;
        this.intelligence = intelligence;
        this.dexterity = dexterity;
        this.constitution = constitution;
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

        final int strength = FileUtils.readWord(data, offset + 0x018);
        final int intelligence = FileUtils.readWord(data, offset + 0x01a);
        final int dexterity = FileUtils.readWord(data, offset + 0x1c);
        final int constitution = FileUtils.readWord(data, offset + 0x1e);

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
                strength,
                intelligence,
                dexterity,
                constitution,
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
        return "Player[" + this.name + ", " + this.race + ", str=" + strength + ", dex=" + dexterity +
                ", con=" + constitution + ", int=" + intelligence + "]";
    }
}
