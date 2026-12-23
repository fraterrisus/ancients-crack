package com.hitchhikerprod.ancients.tasks;

import com.hitchhikerprod.ancients.data.Palette;
import com.hitchhikerprod.ancients.data.Portrait;
import com.hitchhikerprod.ancients.data.SaveGame;
import com.hitchhikerprod.ancients.ui.PartyPane;
import javafx.concurrent.Task;
import javafx.scene.image.Image;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.List;
import java.util.Map;

public class LoadPartyDataTask extends Task<PartyPane.PartyData> {
    private final String dataPath;

    public LoadPartyDataTask(String dataPath) {
        this.dataPath = dataPath;
    }

    @Override
    protected PartyPane.PartyData call() throws IOException {
        final Palette palette = Palette.from(dataPath + "/PALETTE.PAL");

        final Map<Integer, Image> portraits = Portrait.mapFrom(dataPath + "/PORTRAIT.BIN", palette);

        final List<Integer> portraitIds = portraits.keySet().stream().sorted().toList();

        final SaveGame game;
        try (final RandomAccessFile f = new RandomAccessFile(dataPath + "/SAVEGAME.DTA", "r")) {
            final byte[] data = new byte[Math.toIntExact(f.length())];
            f.readFully(data);
            game = SaveGame.from(data);
        }

        return new PartyPane.PartyData(game, portraits, portraitIds);
    }
}
