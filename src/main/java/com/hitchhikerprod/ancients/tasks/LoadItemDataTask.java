package com.hitchhikerprod.ancients.tasks;

import com.hitchhikerprod.ancients.data.Item;
import com.hitchhikerprod.ancients.data.Palette;
import com.hitchhikerprod.ancients.data.Portrait;
import com.hitchhikerprod.ancients.ui.ItemsPane;
import com.hitchhikerprod.ancients.util.FileUtils;
import javafx.concurrent.Task;
import javafx.scene.image.Image;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LoadItemDataTask extends Task<ItemsPane.ItemData> {
    private final String dataPath;

    public LoadItemDataTask(String dataPath) {
        this.dataPath = dataPath;
    }

    @Override
    protected ItemsPane.ItemData call() throws IOException {
        final Palette palette;
        try (final RandomAccessFile f = new RandomAccessFile(dataPath + "/PALETTE.PAL", "r")) {
            final byte[] data = new byte[Math.toIntExact(f.length())];
            f.readFully(data);
            palette = Palette.from(data, 0);
        }

        final Map<Integer, Image> portraits = new HashMap<>();
        try (final RandomAccessFile f = new RandomAccessFile(dataPath + "/ITEMS.BIN", "r")) {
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

        final List<Item> items = new ArrayList<>();
        try (final RandomAccessFile f = new RandomAccessFile(dataPath + "/ITEMS.DTA", "r")) {
            final byte[] data = new byte[Math.toIntExact(f.length())];
            f.readFully(data);

            for (int pointer = 0; pointer < f.length(); pointer += 0x20) {
                final Item mon = Item.from(data, pointer);
                items.add(mon);
            }
        }
        return new ItemsPane.ItemData(items, portraits);
    }
}
