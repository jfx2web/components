package jfx2web;

import java.util.ArrayList;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import org.teavm.jso.JSObject;

/** A shape from path elements: stroked black and not filled, as in JavaFX. */
public class Path extends Shape {
    final ObservableList<PathElement> elements = FXCollections.observableList(new ArrayList<PathElement>());

    public Path(PathElement... elements) {
        getStyleClass().add("path");
        fill.set(null);
        stroke.set(Color.BLACK);
        this.elements.addListener((ListChangeListener<PathElement>) c -> {
            while (c.next()) for (var added : c.getAddedSubList()) added.owner = this;
            redraw();
        });
        this.elements.addAll(elements);
    }

    /** One of its elements has other numbers now. */
    void changed() { redraw(); }

    @Override
    void outline(Outline o) {
        for (var element : elements) element.into(o);
    }

    @Override
    JSObject geometry(JSObject parent) {
        var e = Gfx.svg(parent, "path");
        var d = new StringBuilder();
        for (var element : elements) d.append(element.data()).append(' ');
        Gfx.set(e, "d", d.toString());
        return e;
    }

    public final ObservableList<PathElement> getElements() { return elements; }
}
