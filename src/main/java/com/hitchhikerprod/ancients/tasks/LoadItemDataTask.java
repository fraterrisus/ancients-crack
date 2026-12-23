package com.hitchhikerprod.ancients.tasks;

import com.hitchhikerprod.ancients.data.Item;
import com.hitchhikerprod.ancients.data.Palette;
import com.hitchhikerprod.ancients.data.Portrait;
import com.hitchhikerprod.ancients.ui.ItemsPane;
import javafx.concurrent.Task;
import javafx.scene.image.Image;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class LoadItemDataTask extends Task<ItemsPane.ItemData> {
    private final String dataPath;

    public LoadItemDataTask(String dataPath) {
        this.dataPath = dataPath;
    }

    @Override
    protected ItemsPane.ItemData call() throws IOException {
        final Palette palette = Palette.from(dataPath + "/PALETTE.PAL");

        final Map<Integer, Image> portraits = Portrait.mapFrom(dataPath + "/ITEMS.BIN", palette);

        final List<Item> items = new ArrayList<>();
        try (final RandomAccessFile f = new RandomAccessFile(dataPath + "/ITEMS.DTA", "r")) {
            final byte[] data = new byte[Math.toIntExact(f.length())];
            f.readFully(data);

            for (int pointer = 0; pointer < f.length(); pointer += 0x20) {
                items.add(Item.from(data, pointer));
            }
        }
        return new ItemsPane.ItemData(items, portraits);
    }
}
