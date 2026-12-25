package javafx.scene.control;

import javafx.scene.Node;
import jfx2web.Theme;

import static luvml.E.*;

import jfx2web.modena.LabelCss;
import luvx.mutable.MutableElement_I;

/** A text: a span. */
public class Label extends Labeled {
    @Override protected boolean web_traversableByDefault() { return false; }

    public Label() { this(""); }

    public Label(String text) {
        super(text);
        getStyleClass().add("label");
        Theme.needs("label", LabelCss::rules);
    }

    public Label(String text, Node graphic) {
        this(text);
        setGraphic(graphic);
    }

    @Override
    protected MutableElement_I<?> web_render() { return span(web_content()); }
}
