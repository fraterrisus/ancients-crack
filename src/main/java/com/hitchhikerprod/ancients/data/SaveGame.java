package com.hitchhikerprod.ancients.data;

import com.hitchhikerprod.ancients.util.FileUtils;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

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

    private SaveGame(List<Player> players, int dungeonLevel, int x, int y, Facing facing) {
        this.players = players;
        this.dungeonLevel = new SimpleIntegerProperty(dungeonLevel);
        this.x = new SimpleIntegerProperty(x);
        this.y = new SimpleIntegerProperty(y);
        this.facing = new SimpleObjectProperty<>(facing);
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
    }

    static void main(String[] args) {
        final String filename = args[0];
        try (final RandomAccessFile f = new RandomAccessFile(filename, "r")) {
            final byte[] data = new byte[Math.toIntExact(f.length())];
            f.read(data);
            final SaveGame game = SaveGame.from(data);
            System.out.println(game);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
