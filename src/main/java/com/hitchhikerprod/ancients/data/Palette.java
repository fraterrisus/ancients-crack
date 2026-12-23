package com.hitchhikerprod.ancients.data;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.RandomAccessFile;

public class Palette {
    private final Color[] colors;

    /* color map
        0x1c (28) = #494949
        0x1d      = #383838
        0x1e      = #2c2c2c
        0x3c (60) = #e76d00 (231, 109, 000)
        0x3d (61) = #cf6100
     */

    private Palette(Color[] colors) {
        if (colors.length != 256)
            throw new IllegalArgumentException("Palettes must have 256 colors");
        this.colors = colors;
    }

    public static Palette from(byte[] data, int offset) {
        try {
            final Color[] colors = new Color[256];
            int pointer = offset;
            for (int i = 0; i < 256; i++) {
                // The VGA standard DAC was 6x3 = 18 bits
                // Numbers stored in this palette format are sign extended (sigh) 6b numbers
                // Which we renormalize (0,63) -> (0,255)
                int red = (0x3f & data[pointer++]) << 2;
                int green = (0x3f & data[pointer++]) << 2;
                int blue = (0x3f & data[pointer++]) << 2;
                colors[i] = new Color(red, green, blue);
            }
            return new Palette(colors);
        } catch (IndexOutOfBoundsException e) {
            throw new IllegalArgumentException("Palettes must have 256 colors");
        }
    }

    public static Palette from(String path) throws IOException {
        final Palette palette;
        try (final RandomAccessFile f = new RandomAccessFile(path, "r")) {
            final byte[] data = new byte[Math.toIntExact(f.length())];
            f.readFully(data);
            palette = from(data, 0);
        }
        return palette;
    }

    public Color get(int index) {
        return colors[index];
    }

    public BufferedImage toImage() {
        final BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        int index = 0;
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                image.setRGB(x, y, get(index++).getRGB());
            }
        }
        return image;
    }
}
