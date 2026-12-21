package com.hitchhikerprod.ancients.data;

import com.hitchhikerprod.ancients.util.FileUtils;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.util.Pair;

import java.io.DataOutput;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SaveGame {
    private final List<Player> players;
    private final IntegerProperty dungeonLevel;
    private final IntegerProperty x;
    private final IntegerProperty y;
    private final ObjectProperty<Facing> facing;
    private final IntegerProperty unknown;

    private SaveGame(List<Player> players, int dungeonLevel, int x, int y, Facing facing, int unknown) {
        this.players = players;
        this.dungeonLevel = new SimpleIntegerProperty(dungeonLevel);
        this.x = new SimpleIntegerProperty(x);
        this.y = new SimpleIntegerProperty(y);
        this.facing = new SimpleObjectProperty<>(facing);
        this.unknown = new SimpleIntegerProperty(unknown);
    }

    public ObservableList<Player> players() {
        return FXCollections.observableList(players);
    }

    public IntegerProperty dungeonLevelProperty() {
        return dungeonLevel;
    }

    public IntegerProperty xProperty() {
        return x;
    }

    public IntegerProperty yProperty() {
        return y;
    }

    public ObjectProperty<Facing> facingProperty() {
        return facing;
    }

    public static SaveGame from(byte[] data) {
        final List<Player> players = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            players.add(Player.from(data, (i * 0x029a)));
        }

        final int xRotated = FileUtils.readWord(data, 0x0a70);
        final int yRotated = FileUtils.readWord(data, 0x0a72);
        final int level = FileUtils.readWord(data, 0x0a74);
        final Facing facing = Facing.ofIndex(FileUtils.readWord(data, 0x0a76));
        final int unknown = FileUtils.readWord(data, 0x0a78);

        final Pair<Integer, Integer> unrotated = unrotate(facing, xRotated, yRotated);

        return new SaveGame(players, level, unrotated.getKey(), unrotated.getValue(), facing, unknown);
    }

    public static Pair<Integer, Integer> unrotate(Facing facing, int x, int y) {
        return switch (facing) {
            case NORTH -> new Pair<>(x, y);
            case EAST -> new Pair<>(19 - y, x);
            case SOUTH -> new Pair<>(19 - x, 19 - y);
            case WEST -> new Pair<>(y, 19 - x);
        };
    }

    public static Pair<Integer, Integer> rotate(Facing facing, int x, int y) {
        return switch (facing) {
            case NORTH -> new Pair<>(x, y);
            case EAST -> new Pair<>(y, 19 - x);
            case SOUTH -> new Pair<>(19 - x, 19 - y);
            case WEST -> new Pair<>(19 - y, x);
        };
    }

    public void export(DataOutput out) throws IOException {
        for (Player p : players) p.export(out);
        final byte[] outBytes = new byte[18];
        for (int i = 0; i < 18; i++) outBytes[i] = 0;

        final Pair<Integer, Integer> rotated = rotate(this.facing.get(), this.x.get(), this.y.get());

        outBytes[0x08] = (byte) (rotated.getKey() & 0xff);
        outBytes[0x0a] = (byte) (rotated.getValue() & 0xff);
        outBytes[0x0c] = (byte) (this.dungeonLevel.get() & 0xff);
        outBytes[0x0e] = (byte) (this.facing.get().index() & 0xff);
        outBytes[0x10] = (byte) (this.unknown.get() & 0xff);
        outBytes[0x11] = (byte) ((this.unknown.get() >> 8) & 0xff);

        out.write(outBytes);
    }

    @Override
    public String toString() {
        final StringBuilder str = new StringBuilder();
        str.append(String.format("SaveGame (%d:%d,%d:%s)\n", this.dungeonLevel.get(), this.x.get(), this.y.get(), this.facing.get()));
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

        public int index() {
            return this.index;
        }
    }

    static void main(String[] args) {
        final String filename = args[0];
        SaveGame game;
        try (final RandomAccessFile f = new RandomAccessFile(filename, "r")) {
            final byte[] data = new byte[Math.toIntExact(f.length())];
            f.read(data);
            game = SaveGame.from(data);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        try (final RandomAccessFile f = new RandomAccessFile(filename + ".out", "rw")) {
            game.export(f);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
