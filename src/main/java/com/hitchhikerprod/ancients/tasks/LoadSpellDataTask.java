package com.hitchhikerprod.ancients.tasks;

import com.hitchhikerprod.ancients.data.Spell;
import javafx.concurrent.Task;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LoadSpellDataTask extends Task<List<List<Spell>>> {
    private final String dataPath;

    public LoadSpellDataTask(String dataPath) {
        this.dataPath = dataPath;
    }

    @Override
    protected List<List<Spell>> call() throws IOException {
        long maxProgress = 0;
        final List<Spell> priest = new ArrayList<>();
        final List<Spell> wizard = new ArrayList<>();
        try (
                final RandomAccessFile f1 = new RandomAccessFile(dataPath + "/PRIEST.DTA", "r");
                final RandomAccessFile f2 = new RandomAccessFile(dataPath + "/SPELLS.DTA", "r")
        ) {
            maxProgress = f1.length() + f2.length();

            byte[] data = new byte[Math.toIntExact(f1.length())];
            f1.readFully(data);
            for (int pointer = 0; pointer < f1.length(); pointer += 0x1e) {
                updateProgress(pointer, maxProgress);
                final Spell spell = Spell.from(data, pointer);
                if (Objects.nonNull(spell)) priest.add(spell);
            }

            data = new byte[Math.toIntExact(f2.length())];
            f2.readFully(data);
            for (int pointer = 0; pointer < f2.length(); pointer += 0x1e) {
                updateProgress(f1.length() + pointer, maxProgress);
                final Spell spell = Spell.from(data, pointer);
                if (Objects.nonNull(spell)) wizard.add(spell);
            }
        }

        updateProgress(maxProgress, maxProgress);
        return List.of(priest, wizard);
    }
}
