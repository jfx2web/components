package javafx.scene.shape;

import javafx.scene.paint.Color;
import jfx2web.Gfx;
import jfx2web.Outline;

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
        web_fill.set(null);
        stroke.set(Color.BLACK);
        this.elements.addListener((ListChangeListener<PathElement>) c -> {
            while (c.next()) for (var added : c.getAddedSubList()) added.owner = this;
            web_redraw();
        });
        this.elements.addAll(elements);
    }

    /** One of its elements has other numbers now. */
    void web_changed() { web_redraw(); }

    @Override
    public void web_outline(Outline o) {
        for (var element : elements) element.web_into(o);
    }

    @Override
    public JSObject web_geometry(JSObject parent) {
        var e = Gfx.svg(parent, "path");
        var d = new StringBuilder();
        for (var element : elements) d.append(element.web_data()).append(' ');
        Gfx.set(e, "d", d.toString());
        return e;
    }

    public final ObservableList<PathElement> getElements() { return elements; }
}
