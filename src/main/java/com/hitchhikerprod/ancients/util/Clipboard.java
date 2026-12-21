package com.hitchhikerprod.ancients.util;

import java.util.Optional;

public class Clipboard {
    private static final Clipboard INSTANCE = new Clipboard();

    private Clippable buffer;

    private Clipboard() {
    }

    public static void put(Clippable item) {
        INSTANCE.buffer = item;
    }

    public static void clear() {
        INSTANCE.buffer = null;
    }

    public static Optional<Clippable> get() {
        return Optional.ofNullable(INSTANCE.buffer);
    }
}
