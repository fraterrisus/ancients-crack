package com.hitchhikerprod.ancients.tasks;

import com.hitchhikerprod.ancients.data.Monster;
import javafx.concurrent.Task;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LoadMonsterDataTask extends Task<List<Monster>> {
    private final String dataPath;

    public LoadMonsterDataTask(String dataPath) {
        this.dataPath = dataPath;
    }

    @Override
    protected List<Monster> call() throws IOException {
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
        return monsters;
    }
}
