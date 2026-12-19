package com.hitchhikerprod.ancients.tasks;

import com.hitchhikerprod.ancients.data.SaveGame;
import javafx.concurrent.Task;

import java.io.IOException;
import java.io.RandomAccessFile;

public class LoadSaveGameTask extends Task<SaveGame> {
    private final String dataPath;

    public LoadSaveGameTask(String dataPath) {
        this.dataPath = dataPath;
    }

    @Override
    protected SaveGame call() throws IOException {
        try (final RandomAccessFile f = new RandomAccessFile(dataPath + "/SAVEGAME.DTA", "r")) {
            final byte[] data = new byte[Math.toIntExact(f.length())];
            f.readFully(data);
            final SaveGame game = SaveGame.from(data);
            updateProgress(f.length(), f.length());
            return game;
        }
    }
}
