package com.hitchhikerprod.ancients.data;

import com.hitchhikerprod.ancients.util.Clippable;
import com.hitchhikerprod.ancients.util.FileUtils;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.io.DataOutput;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.EnumSet;

public class Item implements Clippable {
    public static final Item EMPTY = new Item("", -1, Type.MELEE, 0, 0, 0, 0, EnumSet.noneOf(Profession.class),
            EnumSet.noneOf(Slot.class));

    private final StringProperty name;
    private final IntegerProperty count;
    private final ObjectProperty<Type> type;
    private final IntegerProperty value;
    private final IntegerProperty power;
    private final IntegerProperty portraitId;
    private final IntegerProperty id;
    private final EnumSet<Profession> usedBy;
    private final EnumSet<Slot> slots;

    private Item(String name, int count, Type type, int value, int power, int portraitId, int id,
                 EnumSet<Profession> usedBy, EnumSet<Slot> slots) {
        this.name = new SimpleStringProperty(name);
        this.count = new SimpleIntegerProperty(count);
        this.type = new SimpleObjectProperty<>(type);
        this.value = new SimpleIntegerProperty(value);
        this.power = new SimpleIntegerProperty(power);
        this.portraitId = new SimpleIntegerProperty(portraitId);
        this.id = new SimpleIntegerProperty(id);
        this.usedBy = usedBy;
        this.slots = slots;
    }

    public Item(Item that) {
        this(that.name.get(), that.count.get(), that.type.get(), that.value.get(), that.power.get(),
                that.portraitId.get(), that.id.get(), EnumSet.copyOf(that.usedBy), EnumSet.copyOf(that.slots));
    }

    public void copy(Item that) {
        this.name.set(that.name.get());
        this.count.set(that.count.get());
        this.type.set(that.type.get());
        this.value.set(that.value.get());
        this.power.set(that.power.get());
        this.portraitId.set(that.portraitId.get());
        this.id.set(that.id.get());
        this.usedBy.clear();
        this.usedBy.addAll(that.usedBy);
        this.slots.clear();
        this.slots.addAll(that.slots);
    }

    public String getName() {
        return name.get();
    }

    public StringProperty nameProperty() {
        return name;
    }

    public int getCount() {
        return count.get();
    }

    public IntegerProperty countProperty() {
        return count;
    }

    public Type getType() {
        return type.get();
    }

    public ObjectProperty<Type> typeProperty() {
        return type;
    }

    public int getValue() {
        return value.get();
    }

    public IntegerProperty valueProperty() {
        return value;
    }

    public int getPower() {
        return power.get();
    }

    public IntegerProperty powerProperty() {
        return power;
    }

    public int getPortraitId() {
        return portraitId.get();
    }

    public IntegerProperty portraitIdProperty() {
        return portraitId;
    }

    public int getId() {
        return id.get();
    }

    public IntegerProperty idProperty() {
        return id;
    }

    public EnumSet<Profession> getUsedBy() {
        return usedBy;
    }

    public EnumSet<Slot> getSlots() {
        return slots;
    }

    public static Item from(byte[] data, int offset) {
        final StringBuilder nameBuilder = new StringBuilder();
        for (int i = 0; i < 17; i++) {
            if (data[offset + i] == 0) break;
            nameBuilder.appendCodePoint(data[offset + i]);
        }
        if (nameBuilder.isEmpty()) return new Item(EMPTY);

        final int count = FileUtils.readWord(data, offset + 0x10);
        final Type type = Type.ofIndex(FileUtils.readWord(data, offset + 0x12));
        final int value = FileUtils.readWord(data, offset + 0x14);
        final int power = FileUtils.readWord(data, offset + 0x16);
        final int portraitId = FileUtils.readWord(data, offset + 0x18);
        // int 0x1a is always zero
        final int id = FileUtils.readWord(data, offset + 0x1c);
        final int flags = FileUtils.readWord(data, offset + 0x1e);

        final EnumSet<Profession> usedBy = EnumSet.noneOf(Profession.class);
        if ((flags & 0x0001) > 0) usedBy.add(Profession.FIGHTER);
        if ((flags & 0x0002) > 0) usedBy.add(Profession.THIEF);
        if ((flags & 0x0004) > 0) usedBy.add(Profession.WIZARD);
        if ((flags & 0x0008) > 0) usedBy.add(Profession.CLERIC);

        final EnumSet<Slot> slots = EnumSet.noneOf(Slot.class);
        if ((flags & 0x0010) > 0) slots.add(Slot.LEFT_HAND);
        if ((flags & 0x0020) > 0) slots.add(Slot.RIGHT_HAND);
        if ((flags & 0x0040) > 0) slots.add(Slot.HEAD);
        if ((flags & 0x0080) > 0) slots.add(Slot.BELT);
        if ((flags & 0x0100) > 0) slots.add(Slot.FEET);
        if ((flags & 0x0200) > 0) slots.add(Slot.BODY);
        if ((flags & 0x0400) > 0) slots.add(Slot.GLOVES);

        return new Item(nameBuilder.toString(), count, type, value, power, portraitId, id, usedBy, slots);
    }

    public void export(DataOutput out) throws IOException {
        final byte[] outBytes = new byte[32];
        for (int i = 0; i < 32; i++) outBytes[i] = 0;

        if (!this.name.get().isBlank()) {
            final byte[] nameBytes = this.name.get().toLowerCase().getBytes(StandardCharsets.UTF_8);
            System.arraycopy(nameBytes, 0, outBytes, 0, Integer.min(16, nameBytes.length));

            outBytes[0x10] = (byte) (this.count.get() & 0xff);
            outBytes[0x12] = (byte) (this.type.get().index() & 0xff);
            outBytes[0x14] = (byte) (this.value.get() & 0xff);
            outBytes[0x15] = (byte) ((this.value.get() >> 8) & 0xff);
            outBytes[0x16] = (byte) (this.power.get() & 0xff);
            outBytes[0x18] = (byte) (this.portraitId.get() & 0xff);
            outBytes[0x19] = (byte) ((this.portraitId.get() >> 8) & 0xff);
            outBytes[0x1c] = (byte) (this.id.get() & 0xff);

            int flags = 0;
            if (this.usedBy.contains(Profession.FIGHTER)) flags = flags | 0x0001;
            if (this.usedBy.contains(Profession.THIEF)) flags = flags | 0x0002;
            if (this.usedBy.contains(Profession.WIZARD)) flags = flags | 0x0004;
            if (this.usedBy.contains(Profession.CLERIC)) flags = flags | 0x0008;

            if (this.slots.contains(Slot.LEFT_HAND)) flags = flags | 0x0010;
            if (this.slots.contains(Slot.RIGHT_HAND)) flags = flags | 0x0020;
            if (this.slots.contains(Slot.HEAD)) flags = flags | 0x0040;
            if (this.slots.contains(Slot.BELT)) flags = flags | 0x0080;
            if (this.slots.contains(Slot.FEET)) flags = flags | 0x0100;
            if (this.slots.contains(Slot.BODY)) flags = flags | 0x0200;
            if (this.slots.contains(Slot.GLOVES)) flags = flags | 0x0400;

            outBytes[0x1e] = (byte) (flags & 0xff);
            outBytes[0x1f] = (byte) ((flags >> 8) & 0xff);
        }
        out.write(outBytes);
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

        public int index() {
            return this.index;
        }
    }

    public enum Slot {
        LEFT_HAND, RIGHT_HAND, HEAD, BELT, FEET, BODY, GLOVES;
    }

    @Override
    public String toString() {
        return "Item[" +
                FileUtils.reformat(name.get()) +
                ", count=" + count.get() +
                ", type=" + type.get() +
                ", value=" + value.get() +
                ", power=" + power.get() +
                ", portraitId=" + portraitId.get() +
                ", id=" + id.get() +
                ", usedBy=" + usedBy +
                ", slots=" + slots +
                ']';
    }
}
