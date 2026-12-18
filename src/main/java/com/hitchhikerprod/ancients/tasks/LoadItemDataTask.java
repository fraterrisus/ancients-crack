package com.hitchhikerprod.ancients.tasks;

import com.hitchhikerprod.ancients.data.Item;
import javafx.concurrent.Task;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LoadItemDataTask extends Task<List<Item>> {
    private final String dataPath;

    public LoadItemDataTask(String dataPath) {
        this.dataPath = dataPath;
    }

    @Override
    protected List<Item> call() throws IOException {
        final List<Item> Items = new ArrayList<>();
        try (final RandomAccessFile f = new RandomAccessFile(dataPath + "/ITEMS.DTA", "r")) {
            final byte[] data = new byte[Math.toIntExact(f.length())];
            f.readFully(data);

            for (int pointer = 0; pointer < f.length(); pointer += 0x20) {
                updateProgress(pointer, f.length());
                final Item mon = Item.from(data, pointer);
                if (Objects.nonNull(mon)) Items.add(mon);
            }
            updateProgress(f.length(), f.length());
        }
        return Items;
    }
}
