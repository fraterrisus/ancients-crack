package com.hitchhikerprod.ancients.data;

import com.hitchhikerprod.ancients.util.FileUtils;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class Spell {
    public final String name;
    public final int unk_10;
    public final int unk_12;
    public final int powerCost;
    public final When when;
    public final int unk_18;

    private Spell(String name, int unk10, int unk12, int powerCost, When when, int unk18) {
        this.name = name;
        unk_10 = unk10;
        unk_12 = unk12;
        this.powerCost = powerCost;
        this.when = when;
        unk_18 = unk18;
    }

    public enum When {
        ANY(0), COMBAT(1), TRAVEL(2);

        private final int index;

        When(int index) {
            this.index = index;
        }

        public static When ofIndex(int index) {
            return Arrays.stream(When.values())
                    .filter(t -> t.index == index)
                    .findFirst()
                    .orElse(null);
        }
    }

    public static Spell from(byte[] data, int offset) {
        final StringBuilder nameBuilder = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            if (data[offset + i] == 0) break;
            nameBuilder.appendCodePoint(data[offset + i]);
        }
        if (nameBuilder.isEmpty()) return null;

        final int unk_10 = FileUtils.readWord(data, offset + 0x10);
        final int unk_12 = FileUtils.readWord(data, offset + 0x12);
        final int powerCost = FileUtils.readWord(data, offset + 0x14);
        final When when = When.ofIndex(FileUtils.readWord(data, offset + 0x16));
        final int unk_18 = FileUtils.readWord(data, offset + 0x18);
        // 0x1a == 0
        // 0x1c == 0

        return new Spell(nameBuilder.toString(), unk_10, unk_12, powerCost, when, unk_18);
    }

    static void main(String[] args) {
        final String path = args[0];
        for (String filename : List.of("PRIEST.DTA", "SPELLS.DTA")) {
            try (final RandomAccessFile f = new RandomAccessFile(path + "/" + filename, "r")) {
                final byte[] data = new byte[Math.toIntExact(f.length())];
                f.readFully(data);

                System.out.format("%-16s  %4s  %4s  %3s  %6s  %4s\n",
                        "Name", "0x10", "0x12", "Pow", "When", "0x18");

                for (int pointer = 0; pointer < f.length(); pointer += 0x1e) {
                    final Spell spell = Spell.from(data, pointer);
                    if (Objects.isNull(spell)) continue;
                    System.out.format("%-16s  0x%02x  0x%02x  %3d  %6s  0x%02x\n",
                            FileUtils.reformat(spell.name), spell.unk_10, spell.unk_12, spell.powerCost, spell.when,
                            spell.unk_18);
                }
                System.out.println();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
