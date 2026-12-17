package com.hitchhikerprod.ancients.data;

import com.hitchhikerprod.ancients.util.FileUtils;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Objects;

public class Monster {
    public final String name;
    public final int hitDice;
    public final int maxDamage;
    public final int unk_14;
    public final int unk_16;
    public final int unk_18;
    public final int messageId;
    public final int portraitId;
    public final int unk_1e;
    public final int attacksPerRound;
    public final int experience;
    public final int unk_24;
    public final int unk_26;
    public final int unk_28;
    public final int maxGroup;
    public final int id;

    private Monster(String name, int hitDice, int maxDamage, int unk14, int unk16, int unk18, int messageId, int portraitId,
                    int unk1e, int attacks, int experience, int unk24, int unk26, int unk28, int maxGroup, int id
    ) {
        this.name = name;
        this.hitDice = hitDice;
        this.maxDamage = maxDamage;
        unk_14 = unk14;
        unk_16 = unk16;
        unk_18 = unk18;
        // Attack message ("The Evil Priest casts a Magic Missile at...")
        this.messageId = messageId;
        // Address of portrait data?
        this.portraitId = portraitId;
        unk_1e = unk1e;
        this.attacksPerRound = attacks;
        this.experience = experience;
        unk_24 = unk24;
        unk_26 = unk26;
        unk_28 = unk28;
        this.maxGroup = maxGroup;
        this.id = id;
    }

    public static Monster from(byte[] data, int offset) {
        final StringBuilder nameBuilder = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            if (data[offset + i] == 0) break;
            nameBuilder.appendCodePoint(data[offset + i]);
        }
        if (nameBuilder.isEmpty()) return null;

        final int hitDice = FileUtils.readWord(data, offset + 0x10);
        final int damage = FileUtils.readWord(data, offset + 0x12);
        final int unk_14 = FileUtils.readWord(data, offset + 0x14);
        final int unk_16 = FileUtils.readWord(data, offset + 0x16);
        final int unk_18 = FileUtils.readWord(data, offset + 0x18);
        final int messageId = FileUtils.readWord(data, offset + 0x1a);
        final int portraitId = FileUtils.readWord(data, offset + 0x1c);
        final int unk_1e = FileUtils.readWord(data, offset + 0x1e);
        final int attacks = FileUtils.readWord(data, offset + 0x20);
        final int experience = FileUtils.readWord(data, offset + 0x22);
        final int unk_24 = FileUtils.readWord(data, offset + 0x24);
        final int unk_26 = FileUtils.readWord(data, offset + 0x26);
        final int unk_28 = FileUtils.readWord(data, offset + 0x28);
        final int maxGroup = FileUtils.readWord(data, offset + 0x2a);
        final int id = FileUtils.readWord(data, offset + 0x2c);

        return new Monster(nameBuilder.toString(), hitDice, damage, unk_14, unk_16, unk_18, messageId, portraitId,
                unk_1e, attacks, experience, unk_24, unk_26, unk_28, maxGroup, id);
    }

    static void main(String[] args) {
        // MONDATA.DTA
        final String filename = args[0];
        try (final RandomAccessFile f = new RandomAccessFile(filename, "r")) {
            final byte[] data = new byte[Math.toIntExact(f.length())];
            f.readFully(data);

            // 0x16 and 0x18 might be physical/magical resistance

            System.out.format("%2s %-16s  %4s %3s %3s  %4s  %4s  %4s  %4s  %4s  %4s  %4s  %4s  %1s  %4s  %6s\n",
                    "ID", "Name", "HD", "Att", "Dmg", "AC?", "PRs?", "MRs?", "0x1e",
                    "XP", "0x24", "0x26", "0x28", "#", "Spcl", "Icon");

            for (int pointer = 0; pointer < f.length(); pointer += 0x2e) {
                final Monster mon = Monster.from(data, pointer);
                if (Objects.isNull(mon)) continue;
                System.out.format("%02x %-16s  %2dd8 %3d %3d    %2d    %2d    %2d  0x%02x  %4d  0x%02x  %4d  %4d  %1d  0x%02x  0x%04x\n",
                        mon.id, FileUtils.reformat(mon.name), mon.hitDice, mon.attacksPerRound, mon.maxDamage,
                        mon.unk_14, mon.unk_16, mon.unk_18, mon.unk_1e,
                        mon.experience, mon.unk_24, mon.unk_26, mon.unk_28, mon.maxGroup,
                        mon.messageId, mon.portraitId);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
