package com.hitchhikerprod.ancients.data;

import com.hitchhikerprod.ancients.util.FileUtils;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class SaveGame {
    private final List<Player> players;
    private final int dungeonLevel;
    private final int x;
    private final int y;
    private final Facing facing;

    private SaveGame(List<Player> players, int dungeonLevel, int x, int y, Facing facing) {
        this.players = players;
        this.dungeonLevel = dungeonLevel;
        this.x = x;
        this.y = y;
        this.facing = facing;
    }

    public static SaveGame from(byte[] data, int offset) {
        final List<Player> players = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            players.add(Player.from(data, offset + (i * 0x029a)));
        }

        final int xRotated = FileUtils.readWord(data, offset + 0x0a70);
        final int yRotated = FileUtils.readWord(data, offset + 0x0a72);
        final int level = FileUtils.readWord(data, offset + 0x0a74);
        final Facing facing = Facing.ofIndex(FileUtils.readWord(data, offset + 0x0a76));

        final int x, y;
        switch (facing) {
            case NORTH:
                x = xRotated;
                y = yRotated;
                break;
            case EAST:
                x = 19 - yRotated;
                y = xRotated;
                break;
            case SOUTH:
                x = 19 - xRotated;
                y = 19 - yRotated;
                break;
            case WEST:
                x = yRotated;
                y = 19 - xRotated;
                break;
            default:
                x = 0;
                y = 0;
        }

        return new SaveGame(
                players, level, x, y, facing
        );
    }

    @Override
    public String toString() {
        final StringBuilder str = new StringBuilder();
        str.append(String.format("SaveGame (%d:%d,%d:%s)\n", this.dungeonLevel, this.x, this.y, this.facing));
        str.append("Party:\n");
        for (Player p: this.players) {
            str.append("  ").append(p).append("\n");
        }
        return str.toString();
    }

    public enum Facing {
        NORTH(0), EAST(1), SOUTH(2), WEST(3);

        private final int index;

        Facing(int index) {
            this.index = index;
        }

        public static Facing ofIndex(int index) {
            return Arrays.stream(Facing.values())
                    .filter(t -> t.index == index)
                    .findFirst()
                    .orElse(null);
        }
    }

    static void main(String[] args) {
        final String filename = args[0];
        try (final RandomAccessFile f = new RandomAccessFile(filename, "r")) {
            final byte[] data = new byte[0x1000];
            f.read(data);
            final SaveGame game = SaveGame.from(data, 0);
            System.out.println(game);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
