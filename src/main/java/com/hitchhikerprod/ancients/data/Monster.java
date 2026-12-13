package com.hitchhikerprod.ancients.data;

import com.hitchhikerprod.ancients.util.FileUtils;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Objects;

public class Monster {
    public final String name;
    public final int unk_10;
    public final int unk_12;
    public final int unk_14;
    public final int unk_16;
    public final int unk_18;
    public final int unk_1a;
    public final int portraitId;
    public final int unk_1e;
    public final int unk_20;
    public final int experience;
    public final int unk_24;
    public final int unk_26;
    public final int unk_28;
    public final int unk_2a;
    public final int id;

    private Monster(String name, int unk10, int unk12, int unk14, int unk16, int unk18, int unk1a, int portraitId,
                    int unk1e, int unk20, int experience, int unk24, int unk26, int unk28, int unk2a, int id
    ) {
        this.name = name;
        unk_10 = unk10;
        unk_12 = unk12;
        unk_14 = unk14;
        unk_16 = unk16;
        unk_18 = unk18;
        unk_1a = unk1a;
        this.portraitId = portraitId;
        unk_1e = unk1e;
        unk_20 = unk20;
        this.experience = experience;
        unk_24 = unk24;
        unk_26 = unk26;
        unk_28 = unk28;
        unk_2a = unk2a;
        this.id = id;
    }

    public static Monster from(byte[] data, int offset) {
        final StringBuilder nameBuilder = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            if (data[offset + i] == 0) break;
            nameBuilder.appendCodePoint(data[offset + i]);
        }
        if (nameBuilder.isEmpty()) return null;

        final int unk_10 = FileUtils.readWord(data, offset + 0x10);
        final int unk_12 = FileUtils.readWord(data, offset + 0x12);
        final int unk_14 = FileUtils.readWord(data, offset + 0x14);
        final int unk_16 = FileUtils.readWord(data, offset + 0x16);
        final int unk_18 = FileUtils.readWord(data, offset + 0x18);
        final int unk_1a = FileUtils.readWord(data, offset + 0x1a);
        final int portraitId = FileUtils.readWord(data, offset + 0x1c);
        final int unk_1e = FileUtils.readWord(data, offset + 0x1e);
        final int unk_20 = FileUtils.readWord(data, offset + 0x20);
        final int experience = FileUtils.readWord(data, offset + 0x22);
        final int unk_24 = FileUtils.readWord(data, offset + 0x24);
        final int unk_26 = FileUtils.readWord(data, offset + 0x26);
        final int unk_28 = FileUtils.readWord(data, offset + 0x28);
        final int unk_2a = FileUtils.readWord(data, offset + 0x2a);
        final int id = FileUtils.readWord(data, offset + 0x2c);

        return new Monster(nameBuilder.toString(), unk_10, unk_12, unk_14, unk_16, unk_18, unk_1a, portraitId, unk_1e,
                unk_20, experience, unk_24, unk_26, unk_28, unk_2a, id);
    }

    static void main(String[] args) {
        // MONDATA.DTA
        final String filename = args[0];
        try (final RandomAccessFile f = new RandomAccessFile(filename, "r")) {
            final byte[] data = new byte[Math.toIntExact(f.length())];
            f.readFully(data);

            System.out.format("%-16s  %4s  %4s  %4s  %4s  %4s  %4s  %6s  %4s  %4s  %4s  %4s  %4s  %4s  %4s  %4s\n",
                    "Name", "0x10", "0x12", "0x14", "0x16", "0x18", "0x1a", "Icon", "0x1e",
                    "0x20", "Exp.", "0x24", "0x26", "0x28", "0x2a", "ID");

            for (int pointer = 0; pointer < f.length(); pointer += 0x2e) {
                final Monster mon = Monster.from(data, pointer);
                if (Objects.isNull(mon)) continue;
                System.out.format("%-16s  0x%02x  0x%02x  0x%02x  0x%02x  0x%02x  0x%02x  0x%04x  0x%02x  0x%02x  %4d  0x%02x  0x%02x  0x%02x  0x%02x  0x%02x\n",
                        FileUtils.reformat(mon.name), mon.unk_10, mon.unk_12, mon.unk_14, mon.unk_16, mon.unk_18,
                        mon.unk_1a, mon.portraitId, mon.unk_1e, mon.unk_20, mon.experience, mon.unk_24, mon.unk_26, mon.unk_28,
                        mon.unk_2a, mon.id);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
