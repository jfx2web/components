package jfx2web;

import javafx.beans.value.ObservableValue;

/** A JavaFX pseudo-class the browser lacks, as a word on the element: {@code data-fx="selected horizontal"}, matched by {@code [data-fx~="selected"]}. */
final class Pseudo {
    private Pseudo() {}

    static Binding of(String state, ObservableValue<Boolean> on) {
        return new Binding("fx:" + state, on, (el, v) -> Dom.word(el, "data-fx", state, Boolean.TRUE.equals(v)));
    }
}
