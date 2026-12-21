package com.hitchhikerprod.ancients.util;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.util.Optional;

public class Clipboard {
    private static final Clipboard INSTANCE = new Clipboard();

    private final ObjectProperty<Clippable> buffer = new SimpleObjectProperty<>();

    private Clipboard() {
    }

    public static void put(Clippable item) {
        INSTANCE.buffer.set(item);
    }

    public static void clear() {
        INSTANCE.buffer.set(null);
    }

    public static Optional<Clippable> get() {
        return Optional.ofNullable(INSTANCE.buffer.get());
    }

    public static ObjectProperty<Clippable> bufferProperty() {
        return INSTANCE.buffer;
    }
}
