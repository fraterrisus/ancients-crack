package com.hitchhikerprod.ancients.data;

import java.util.Arrays;

public enum Profession {
    WARRIOR(0), ROGUE(1), CLERIC(2), MAGE(3);

    private final int index;

    Profession(int index) {
        this.index = index;
    }

    public static Profession ofIndex(int index) {
        return Arrays.stream(Profession.values())
                .filter(t -> t.index == index)
                .findFirst()
                .orElse(null);
    }

    public int index() {
        return this.index;
    }
}
