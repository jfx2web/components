package jfx2web.demo;

import static luvml.A.*;
import static luvml.E.*;
import static jfx2web.Bind.*;

import javafx.beans.property.SimpleIntegerProperty;
import jfx2web.Live;
import org.teavm.jso.dom.html.HTMLDocument;

/** The JavaFX counter, in the browser: the label and the buttons follow one IntegerProperty. */
public final class CounterMain {
    public static void main(String[] args) {
        var count = new SimpleIntegerProperty(0);
        Live.mount(HTMLDocument.current().getElementById("app"),
            div(class_("counter"),
                span(id("label"), text(count.asString("Count: %d"))),
                button(id("minus"), disabled(count.lessThanOrEqualTo(0)), onclick(() -> count.set(count.get() - 1)), "-"),
                button(id("plus"), disabled(count.greaterThanOrEqualTo(10)), onclick(() -> count.set(count.get() + 1)), "+")));
    }
}
