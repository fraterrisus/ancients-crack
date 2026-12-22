package com.hitchhikerprod.ancients.util;

import javafx.scene.paint.Color;

import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;

public class FileUtils {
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

    /**
     * Converts a Color into an ARGB integer.
     */
    public static int convertColor(Color c) {
        int v = 0xff000000;
        v = v | ((int) (256 * c.getRed())) << 16;
        v = v | ((int) (256 * c.getGreen())) << 8;
        v = v | ((int) (256 * c.getBlue()));
        return v;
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
}
