package com.hitchhikerprod.ancients.tasks;

import com.hitchhikerprod.ancients.data.Monster;
import com.hitchhikerprod.ancients.data.Palette;
import com.hitchhikerprod.ancients.data.Portrait;
import com.hitchhikerprod.ancients.ui.MonstersPane;
import javafx.concurrent.Task;
import javafx.scene.image.Image;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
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
        final Palette palette = Palette.from(dataPath + "/PALETTE.PAL");

        final Map<Integer, Image> portraits = Portrait.mapFrom(dataPath + "/MONSTER.BIN", palette);

        final List<Monster> monsters = new ArrayList<>();
        try (final RandomAccessFile f = new RandomAccessFile(dataPath + "/MONDATA.DTA", "r")) {
            final byte[] data = new byte[Math.toIntExact(f.length())];
            f.readFully(data);

            for (int pointer = 0; pointer < f.length(); pointer += 0x2e) {
                final Monster mon = Monster.from(data, pointer);
                if (Objects.nonNull(mon)) monsters.add(mon);
            }
        }

        return new MonstersPane.MonsterData(monsters, portraits);
    }
}
