package com.hitchhikerprod.ancients.data;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SaveGame {
    private final List<Player> players;

    private SaveGame(List<Player> players) {
        this.players = players;
    }

    public static SaveGame from(byte[] data, int offset) {
        final List<Player> players = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            players.add(Player.from(data, offset + (i * 0x029a)));
        }

        return new SaveGame(
                players
        );
    }

    @Override
    public String toString() {
        final StringBuilder str = new StringBuilder();
        str.append("Players:");
        str.append(this.players.stream().map(Player::toString).collect(Collectors.joining(", ")));
        return str.toString();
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
