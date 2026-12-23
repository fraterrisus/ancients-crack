package com.hitchhikerprod.ancients.data;

import com.hitchhikerprod.ancients.util.FileUtils;
import javafx.scene.image.Image;

import javax.imageio.ImageIO;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.HashMap;
import java.util.Map;

public class Portrait {
    private int xdim;
    private int ydim;
    private final byte[][] pixels;
    private Palette palette;

    private Portrait(byte[][] pixels, int xdim, int ydim, Palette palette) {
        this.xdim = xdim;
        this.ydim = ydim;
        this.pixels = pixels;
        this.palette = palette;
    }

    public static Portrait from(byte[] data, int offset, Palette palette) {
        // xdim in pixels?, divide by 8
        final int xdim = FileUtils.readWord(data, offset) >> 3;
        final int ydim = FileUtils.readWord(data, offset + 2);
        final byte[][] pixels = new byte[ydim][xdim];

        int pointer = offset + 4;
        for (int y = 0; y < ydim; y++) {
            System.arraycopy(data, pointer, pixels[y], 0, xdim);
            pointer += xdim;
        }

        return new Portrait(pixels, xdim, ydim, palette);
    }

    public static Map<Integer, Image> mapFrom(String portraitPath, Palette palette) throws IOException {
        final Map<Integer, Image> portraits = new HashMap<>();
        try (final RandomAccessFile f = new RandomAccessFile(portraitPath, "r")) {
            final int fileSize = Math.toIntExact(f.length());
            final byte[] data = new byte[fileSize];
            f.readFully(data);
            int pointer = 0x02;
            while (pointer < fileSize) {
                final Portrait portrait = from(data, pointer, palette);
                final Image image = FileUtils.convertImage(portrait.toImage());
                portraits.put(pointer, image);
                pointer += portrait.size();
            }
        }
        return portraits;
    }

    public BufferedImage toImage() {
        final BufferedImage image = new BufferedImage(xdim, ydim, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < ydim; y++) {
            for (int x = 0; x < xdim; x++) {
                final int rgb = (palette.get(0xff & (int) pixels[y][x])).getRGB();
                image.setRGB(x, y, rgb);
            }
        }
        return image;
    }

    public int size() {
        return 4 + (xdim * ydim);
    }

    static void main(String[] args) {
        final String path = args[0];

        final Palette palette;
        try (final RandomAccessFile f = new RandomAccessFile(path + "/PALETTE.PAL", "r")) {
            final byte[] data = new byte[Math.toIntExact(f.length())];
            f.readFully(data);
            palette = Palette.from(data, 0);
//            ImageIO.write(FileUtils.scale(palette.toImage(), 4, AffineTransformOp.TYPE_NEAREST_NEIGHBOR),
//                    "png", new File(path + "/palette.png"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        try (final RandomAccessFile f = new RandomAccessFile(path + "/ITEMS.BIN", "r")) {
            final int fileSize = Math.toIntExact(f.length());
            final byte[] data = new byte[fileSize];
            f.readFully(data);
            int pointer = 0x02;
            int index = 1;
            while (pointer < fileSize) {
                final Portrait p = Portrait.from(data, pointer, palette);
                pointer += p.size();
                final String filename = String.format("%s/ITEMS.BIN.png/image%02d.png", path, index++);
                ImageIO.write(FileUtils.scale(p.toImage(), 4, AffineTransformOp.TYPE_NEAREST_NEIGHBOR),
                        "png", new File(filename));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
