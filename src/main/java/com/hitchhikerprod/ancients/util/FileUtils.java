package com.hitchhikerprod.ancients.util;

public class FileUtils {
    public static int readWord(byte[] data, int offset) {
        return ((data[offset + 1] & 0xff) << 8) | (data[offset] & 0xff);
    }

    public static String reformat(String raw) {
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
}
