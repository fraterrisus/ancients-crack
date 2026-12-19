package com.hitchhikerprod.ancients.util;

import java.text.FieldPosition;
import java.text.Format;
import java.text.ParsePosition;

public class EnumFormat<T extends Enum<T>> extends Format {
    private final Class<T> klass;

    private EnumFormat(Class<T> klass) {
        this.klass = klass;
    }

    public static <S extends Enum<S>> EnumFormat<?> getInstance(Class<S> klass) {
        return new EnumFormat<>(klass);
    }

    @Override
    public Object parseObject(String source, ParsePosition pos) {
        final int base = pos.getIndex();
        int end = base + 1;
        while (end <= source.length()) {
            try {
                final T value = T.valueOf(klass, source.substring(base, end));
                pos.setIndex(end);
                return value;
            } catch (IllegalArgumentException e) {
                end++;
            }
        }
        pos.setErrorIndex(base);
        return null;
    }

    @Override
    public StringBuffer format(
            Object o,
            StringBuffer stringBuffer,
            FieldPosition fieldPosition
    ) {
        if (klass.isInstance(o)) {
            final T foo = klass.cast(o);
            stringBuffer.append(foo.name());
            return stringBuffer;
        } else {
            throw new IllegalArgumentException();
        }
    }
}
