package jfx2web;

import java.util.function.Function;
import javafx.util.StringConverter;

/** A StringConverter out of two lambdas: the default converters of the spinner and the date picker. */
public final class Converter<T> extends StringConverter<T> {
    final Function<T, String> show;
    final Function<String, T> read;

    public Converter(Function<T, String> show, Function<String, T> read) {
        this.show = show;
        this.read = read;
    }

    @Override public String toString(T value) { return value == null ? "" : show.apply(value); }
    @Override public T fromString(String text) { return read.apply(text); }
}
