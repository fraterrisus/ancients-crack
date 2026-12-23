package com.hitchhikerprod.ancients.tasks;

import com.hitchhikerprod.ancients.data.MapData;
import com.hitchhikerprod.ancients.util.FileUtils;
import javafx.concurrent.Task;
import javafx.scene.image.Image;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;

public class LoadMapsTask extends Task<List<Image>> {
    private final String dataPath;

    public LoadMapsTask(String dataPath) {
        this.dataPath = dataPath;
    }

    @Override
    protected List<Image> call() throws IOException {
        final List<Image> maps = new ArrayList<>();
        for (int level = 0; level < 10; level++) {
            final String filename = String.format("%s/MAP%d.DTA", dataPath, level);
            try (final RandomAccessFile f = new RandomAccessFile(filename, "r")) {
                updateProgress(level, 10);
                final byte[] data = new byte[Math.toIntExact(f.length())];
                f.readFully(data);
                final MapData map = MapData.from(data, 0);
                final BufferedImage inputImage = map.draw();
                final Image outputImage = FileUtils.convertImage(inputImage);
                maps.add(outputImage);
            }
            updateProgress(10, 10);
        }
        return maps;
    }
}
