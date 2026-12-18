package com.hitchhikerprod.ancients.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.util.Objects;
import java.util.prefs.Preferences;

public class AppPreferences {
    private static final AppPreferences INSTANCE = new AppPreferences();

    public static AppPreferences getInstance() {
        return INSTANCE;
    }

    private static final String NODE_NAME = "com.hitchhikerprod.ancients";

    private static final String GAME_DATA_PATH = "file.data";
    private final StringProperty gameDataPath = new SimpleStringProperty();

    private final Preferences onDisk = Preferences.userRoot().node(NODE_NAME);

    private AppPreferences() {
        gameDataPath.set(onDisk.get(GAME_DATA_PATH, null));
        gameDataPath.addListener((obs, oVal, nVal) -> {
            if (Objects.isNull(nVal)) onDisk.remove(GAME_DATA_PATH);
            else onDisk.put(GAME_DATA_PATH, nVal);
        });
        System.out.println("Preferences file: " + onDisk.absolutePath());
    }

    public StringProperty gameDataPathProperty() {
        return gameDataPath;
    }

    public record Frozen(
            String gameDataPath
    ) {
    }

    public static Frozen getFrozen() {
        return new Frozen(
                INSTANCE.gameDataPath.get()
        );
    }
}
