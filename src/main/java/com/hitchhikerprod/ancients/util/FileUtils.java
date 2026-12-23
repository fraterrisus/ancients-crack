package com.hitchhikerprod.ancients.util;

import javafx.scene.image.Image;

import javax.imageio.ImageIO;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class FileUtils {
    public static int readByte(byte[] data, int offset) {
        return data[offset] & 0xff;
    }

    public static int readWord(byte[] data, int offset) {
        return ((data[offset + 1] & 0xff) << 8) | (data[offset] & 0xff);
    }

    public static int readQuad(byte[] data, int offset) {
        int value = 0;
        for (int i = 0; i < 4; i++) {
            value = value | ((data[offset + i] & 0xff) << (8 * i));
        }
        return value;
    }

    public static void writeByte(byte[] data, int offset, int value) {
        data[offset] = (byte) (value & 0xff);
    }

    public static void writeWord(byte[] data, int offset, int value) {
        data[offset] = (byte) (value & 0xff);
        data[offset + 1] = (byte) ((value >> 8) & 0xff);
    }

    public static void writeQuad(byte[] data, int offset, int value) {
        data[offset] = (byte) (value & 0xff);
        data[offset + 1] = (byte) ((value >> 8) & 0xff);
        data[offset + 2] = (byte) ((value >> 16) & 0xff);
        data[offset + 3] = (byte) ((value >> 24) & 0xff);
    }

    public static String reformat(String raw) {
        if (raw.isBlank()) return "—";
        final StringBuilder formatted = new StringBuilder();
        boolean first = true;
        for (char ch : raw.toCharArray()) {
            if (ch == '_') {
                formatted.append(' ');
                first = true;
            } else if (first) {
                formatted.append(Character.toUpperCase(ch));
                first = false;
            } else {
                formatted.append(ch);
            }
        }
        return formatted.toString();
    }

    public static BufferedImage scale(final BufferedImage before, final double scale, final int type) {
        int w = before.getWidth();
        int h = before.getHeight();
        int w2 = (int) (w * scale);
        int h2 = (int) (h * scale);
        BufferedImage after = new BufferedImage(w2, h2, before.getType());
        AffineTransform scaleInstance = AffineTransform.getScaleInstance(scale, scale);
        AffineTransformOp scaleOp = new AffineTransformOp(scaleInstance, type);
        scaleOp.filter(before, after);
        return after;
    }

    public static Image convertImage(BufferedImage inputImage) throws IOException {
        final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ImageIO.write(inputImage, "png", outputStream);
        final ByteArrayInputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());
        final Image outputImage = new Image(inputStream);
        return outputImage;
    }
}
