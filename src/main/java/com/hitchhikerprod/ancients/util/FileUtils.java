package com.hitchhikerprod.ancients.util;

public class FileUtils {
    public static int readWord(byte[] data, int offset) {
        return ((data[offset + 1] & 0xff) << 8) | (data[offset] & 0xff);
    }
}
