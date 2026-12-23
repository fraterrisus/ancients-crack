package com.hitchhikerprod.ancients.tasks;

import com.hitchhikerprod.ancients.data.Monster;
import com.hitchhikerprod.ancients.data.Palette;
import com.hitchhikerprod.ancients.data.Portrait;
import com.hitchhikerprod.ancients.ui.MonstersPane;
import com.hitchhikerprod.ancients.util.FileUtils;
import javafx.concurrent.Task;
import javafx.scene.image.Image;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class LoadMonsterDataTask extends Task<MonstersPane.MonsterData> {
    private final String dataPath;

    public LoadMonsterDataTask(String dataPath) {
        this.dataPath = dataPath;
    }

    @Override
    protected MonstersPane.MonsterData call() throws IOException {
        final Palette palette;
        try (final RandomAccessFile f = new RandomAccessFile(dataPath + "/PALETTE.PAL", "r")) {
            final byte[] data = new byte[Math.toIntExact(f.length())];
            f.readFully(data);
            palette = Palette.from(data, 0);
        }

        final Map<Integer, Image> portraits = new HashMap<>();
        try (final RandomAccessFile f = new RandomAccessFile(dataPath + "/MONSTER.BIN", "r")) {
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

        final List<Monster> monsters = new ArrayList<>();
        try (final RandomAccessFile f = new RandomAccessFile(dataPath + "/MONDATA.DTA", "r")) {
            final byte[] data = new byte[Math.toIntExact(f.length())];
            f.readFully(data);

            for (int pointer = 0; pointer < f.length(); pointer += 0x2e) {
                updateProgress(pointer, f.length());
                final Monster mon = Monster.from(data, pointer);
                if (Objects.nonNull(mon)) monsters.add(mon);
            }
            updateProgress(f.length(), f.length());
        }

        return new MonstersPane.MonsterData(monsters, portraits);
    }
}
