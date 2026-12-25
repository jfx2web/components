package javafx.scene.control;

import javafx.scene.Node;
import jfx2web.Bind;
import jfx2web.Theme;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.HyperlinkCss;

/** A link that runs its onAction handler. It has no address, so it is a button, styled as a link. */
public class Hyperlink extends ButtonBase {
    final BooleanProperty visited = new SimpleBooleanProperty(this, "visited", false);

    public Hyperlink() { this(""); }

    public Hyperlink(String text) {
        super(text);
        getStyleClass().add("hyperlink");
        Theme.needs("hyperlink", HyperlinkCss::rules);
    }

    public Hyperlink(String text, Node graphic) {
        this(text);
        setGraphic(graphic);
    }

    @Override
    protected MutableElement_I<?> web_render() {
        return button(typeButton(), web_content(), onclick(this::fire), Bind.pseudoClass("visited", visited));
    }

    @Override
    public void fire() {
        if (isDisable()) return;
        if (!visited.isBound()) setVisited(true);
        super.fire();
    }

    public final BooleanProperty visitedProperty() { return visited; }
    public final boolean isVisited() { return visited.get(); }
    public final void setVisited(boolean value) { visited.set(value); }
}
