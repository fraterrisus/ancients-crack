package com.hitchhikerprod.ancients.data;

import com.hitchhikerprod.ancients.util.FileUtils;

import java.io.IOException;
import java.io.RandomAccessFile;

public class MapData {
    public final int xDim;
    public final int yDim;
    public final Square[][] squares;

    private MapData(int xDim, int yDim, Square[][] squares) {
        this.xDim = xDim;
        this.yDim = yDim;
        this.squares = squares;
    }

    public static MapData from(byte[] data, int offset) {
        final int xDim = FileUtils.readWord(data, offset);
        final int yDim = FileUtils.readWord(data, offset + 2);
        final Square[][] squares = new Square[yDim][xDim];
        int o = offset + 4;
        for (int y = 0; y < yDim; y++) {
            for (int x = 0; x < xDim; x++) {
                squares[y][x] = new Square(FileUtils.readWord(data, o));
                o = o + 2;
            }
        }
        return new MapData(xDim, yDim, squares);
    }

    public record Square(int value) {}

    static void main(String[] args) {
        final String filename = args[0];
        try (final RandomAccessFile f = new RandomAccessFile(filename, "r")) {
            final byte[] data = new byte[Math.toIntExact(f.length())];
            f.readFully(data);
            final MapData map = MapData.from(data, 0);
            System.out.format("[%d x %d]\n", map.xDim, map.yDim);
            for (int y = 0; y < map.yDim; y++) {
                for (int x = map.xDim - 1; x >= 0; x--) {
                    final int value = map.squares[y][x].value();
                    final String rep = switch (value) {
                        case 0 -> "  ";
                        case 1 -> " #";
                        case 2 -> " O";
                        default -> (value > 0x8000) ? " *" : " ?";
                    };
                    System.out.print(rep);
                }
                System.out.println();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
