package com.hitchhikerprod.ancients.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FileUtilsTest {
    @Test
    public void readWord() {
        final byte[] data = {(byte) 0xaa, (byte) 0xbb, (byte) 0xcc, (byte) 0xdd};
        assertEquals(0x0000ccbb, FileUtils.readWord(data, 1));
    }

    @Test
    public void readQuad() {
        final byte[] data = {(byte) 0xaa, (byte) 0xbb, (byte) 0xcc, (byte) 0xdd};
        assertEquals(0xddccbbaa, FileUtils.readQuad(data, 0));
    }

    @Test
    public void roundTrip() {
        final byte[] data = new byte[10];
        final int value = 0xaabbccdd;
        FileUtils.writeQuad(data, 2, value);
        assertEquals(value, FileUtils.readQuad(data, 2));
    }
}
