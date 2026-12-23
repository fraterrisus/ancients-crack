package com.hitchhikerprod.ancients.tasks;

import com.hitchhikerprod.ancients.data.Palette;
import com.hitchhikerprod.ancients.data.Portrait;
import com.hitchhikerprod.ancients.data.SaveGame;
import com.hitchhikerprod.ancients.ui.PartyPane;
import com.hitchhikerprod.ancients.util.FileUtils;
import javafx.concurrent.Task;
import javafx.scene.image.Image;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LoadPartyDataTask extends Task<PartyPane.PartyData> {
    private final String dataPath;

    public LoadPartyDataTask(String dataPath) {
        this.dataPath = dataPath;
    }

    @Override
    protected PartyPane.PartyData call() throws IOException {
        final Palette palette;
        try (final RandomAccessFile f = new RandomAccessFile(dataPath + "/PALETTE.PAL", "r")) {
            final byte[] data = new byte[Math.toIntExact(f.length())];
            f.readFully(data);
            palette = Palette.from(data, 0);
        }

        final Map<Integer, Image> portraits = new HashMap<>();
        try (final RandomAccessFile f = new RandomAccessFile(dataPath + "/PORTRAIT.BIN", "r")) {
            final int fileSize = Math.toIntExact(f.length());
            final byte[] data = new byte[fileSize];
            f.readFully(data);
            int pointer = 0x02;
            while (pointer < fileSize) {
                final Portrait portrait = Portrait.from(data, pointer, palette);
                final Image image = FileUtils.convertImage(portrait.toImage());
                portraits.put(pointer, image);
                pointer += portrait.size();
            }
        }

        final List<Integer> portraitIds = portraits.keySet().stream().sorted().toList();

        final SaveGame game;
        try (final RandomAccessFile f = new RandomAccessFile(dataPath + "/SAVEGAME.DTA", "r")) {
            final byte[] data = new byte[Math.toIntExact(f.length())];
            f.readFully(data);
            game = SaveGame.from(data);
            updateProgress(f.length(), f.length());
        }

        return new PartyPane.PartyData(game, portraits, portraitIds);
    }
}
