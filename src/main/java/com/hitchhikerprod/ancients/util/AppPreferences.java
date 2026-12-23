package com.hitchhikerprod.ancients.util;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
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

    private static final String UI_SIZE_PATH = "ui.size";
    private final StringProperty uiSize = new SimpleStringProperty();

    private static final String SHOW_ICONS_PATH = "ui.icons";
    private final BooleanProperty showIcons = new SimpleBooleanProperty();

    private final Preferences onDisk = Preferences.userRoot().node(NODE_NAME);

    private AppPreferences() {
        gameDataPath.set(onDisk.get(GAME_DATA_PATH, null));
        gameDataPath.addListener((obs, oVal, nVal) -> {
            if (Objects.isNull(nVal)) onDisk.remove(GAME_DATA_PATH);
            else onDisk.put(GAME_DATA_PATH, nVal);
        });

        uiSize.set(onDisk.get(UI_SIZE_PATH, "small"));
        uiSize.addListener((obs, oVal, nVal) -> {
            if (Objects.isNull(nVal)) onDisk.remove(UI_SIZE_PATH);
            else onDisk.put(UI_SIZE_PATH, nVal);
        });

        showIcons.set(onDisk.getBoolean(SHOW_ICONS_PATH, false));
        showIcons.addListener((obs, oVal, nVal) -> {
            if (Objects.isNull(nVal)) onDisk.remove(SHOW_ICONS_PATH);
            else onDisk.putBoolean(SHOW_ICONS_PATH, nVal);
        });
    }

    public StringProperty gameDataPathProperty() {
        return gameDataPath;
    }

    public StringProperty uiSizeProperty() {
        return uiSize;
    }

    public BooleanProperty showIconsProperty() { return showIcons; }
}
