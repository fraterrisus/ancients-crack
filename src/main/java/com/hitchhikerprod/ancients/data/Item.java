package com.hitchhikerprod.ancients.data;

import com.hitchhikerprod.ancients.util.FileUtils;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Objects;

public class Item {
    public final String name;
    public final int count;
    public final Type type;
    public final int value;
    public final int power;
    public final int portraitId;
    public final int id;
    public final EnumSet<Profession> usedBy;
    public final EnumSet<Slot> slots;
    public final int unk_0x1e;

    private Item(String name, int count, Type type, int value, int power, int portraitId, int id,
                 EnumSet<Profession> usedBy, EnumSet<Slot> slots, int unk_0x1e) {
        this.name = name;
        this.count = count;
        this.type = type;
        this.value = value;
        this.power = power;
        this.portraitId = portraitId;
        this.id = id;
        this.usedBy = usedBy;
        this.slots = slots;
        this.unk_0x1e = unk_0x1e;
    }

    public static Item from(byte[] data, int offset) {
        final StringBuilder nameBuilder = new StringBuilder();
        for (int i = 0; i < 17; i++) {
            if (data[offset + i] == 0) break;
            nameBuilder.appendCodePoint(data[offset + i]);
        }
        if (nameBuilder.isEmpty()) return null;

        final int count = FileUtils.readWord(data, offset + 0x10);
        final Type type = Type.ofIndex(FileUtils.readWord(data, offset + 0x12));
        final int value = FileUtils.readWord(data, offset + 0x14);
        final int power = FileUtils.readWord(data, offset + 0x16);
        final int portraitId = FileUtils.readWord(data, offset + 0x18);
        final int id = FileUtils.readWord(data, offset + 0x1c);
        final int unk_0x1e = FileUtils.readWord(data, offset + 0x1e);

        final EnumSet<Profession> usedBy = EnumSet.noneOf(Profession.class);
        if ((unk_0x1e & 0x0001) > 0) usedBy.add(Profession.FIGHTER);
        if ((unk_0x1e & 0x0002) > 0) usedBy.add(Profession.THIEF);
        if ((unk_0x1e & 0x0004) > 0) usedBy.add(Profession.WIZARD);
        if ((unk_0x1e & 0x0008) > 0) usedBy.add(Profession.CLERIC);

        final EnumSet<Slot> slots = EnumSet.noneOf(Slot.class);
        if ((unk_0x1e & 0x0010) > 0) slots.add(Slot.LEFT_HAND);
        if ((unk_0x1e & 0x0020) > 0) slots.add(Slot.RIGHT_HAND);
        if ((unk_0x1e & 0x0040) > 0) slots.add(Slot.HEAD);
        if ((unk_0x1e & 0x0080) > 0) slots.add(Slot.BELT);
        if ((unk_0x1e & 0x0100) > 0) slots.add(Slot.FEET);
        if ((unk_0x1e & 0x0200) > 0) slots.add(Slot.BODY);
        if ((unk_0x1e & 0x0400) > 0) slots.add(Slot.GLOVES);

        return new Item(nameBuilder.toString(), count, type, value, power, portraitId, id, usedBy, slots, unk_0x1e);
    }

    public enum Type {
        MELEE(1), MISSILE(2), ARMOR(3), POTION(4), SCROLL(5), WAND(6), SPECIAL(7);

        private final int index;

        Type(int index) {
            this.index = index;
        }

        public static Type ofIndex(int index) {
            return Arrays.stream(Type.values())
                    .filter(t -> t.index == index)
                    .findFirst()
                    .orElse(null);
        }
    }

    public enum Slot {
        LEFT_HAND, RIGHT_HAND, HEAD, BELT, FEET, BODY, GLOVES;
    }

    @Override
    public String toString() {
        return "Item[" +
                name +
                ", count=" + count +
                ", type=" + type +
                ", value=" + value +
                ", power=" + power +
                ", portraitId=" + portraitId +
                ", id=" + id +
                ", usedBy=" + usedBy +
                ", slots=" + slots +
                ", unk_0x1e=" + unk_0x1e +
                ']';
    }

    static void main(String[] args) {
        // ARM.DTA: shop inventory
        // ITEMS.DTA: items you can find in the dungeon
        final String filename = args[0];
        try (final RandomAccessFile f = new RandomAccessFile(filename, "r")) {
            final byte[] data = new byte[0x20];
            System.out.format("%-16s  %2s  %8s  %4s  %2s  %6s  %4s  %s\n",
                    "Name", "#", "Type", "Val", "Pw", "Icon", "ID", "Where, Who");

            while (f.getFilePointer() < f.length()) {
                f.readFully(data);
                final Item item = Item.from(data, 0);
                if (Objects.isNull(item)) continue;
                System.out.format("%-16s  %2d  %8s  %4d  %2d  0x%04x  0x%02x  %s  %s\n",
                        FileUtils.reformat(item.name), item.count + 1, item.type, item.value, item.power,
                        item.portraitId, item.id, item.slots, item.usedBy);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
}
