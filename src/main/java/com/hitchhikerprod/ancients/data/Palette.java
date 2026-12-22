package com.hitchhikerprod.ancients.data;

import java.awt.*;
import java.awt.image.BufferedImage;

public class Palette {
    private final Color[] colors;

    /* color map
        0x1c = #494949
        0x1d = #383838
        0x1e = #2c2c2c
        0x3c = #e76d00
        0x3d = #cf6100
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
                int red = 0xff & data[pointer++];
                int green = 0xff & data[pointer++];
                int blue = 0xff & data[pointer++];
                colors[i] = new Color(red, green, blue);
            }
            return new Palette(colors);
        } catch (IndexOutOfBoundsException e) {
            throw new IllegalArgumentException("Palettes must have 256 colors");
        }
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
