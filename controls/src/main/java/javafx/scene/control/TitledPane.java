package javafx.scene.control;

import javafx.scene.Node;
import jfx2web.Bind;
import jfx2web.Slot;
import jfx2web.Theme;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.TitledPaneCss;

/** A title that shows and hides its content. The title is a button: a click, Enter or Space toggles it. */
public class TitledPane extends Labeled {
    final BooleanProperty expanded = new SimpleBooleanProperty(this, "expanded", true);
    final BooleanProperty collapsible = new SimpleBooleanProperty(this, "collapsible", true);
    final ObjectProperty<Node> content = new SimpleObjectProperty<>(this, "content");
    private final Slot body = Slot.filled("content", styleAttr("grid-template-columns:minmax(0,1fr)"));

    public TitledPane() { this("", null); }

    public TitledPane(String title, Node content) {
        super(title);
        getStyleClass().add("titled-pane");
        Theme.needs("titled-pane", TitledPaneCss::rules);
        body.managedProperty().bind(expanded);
        this.content.addListener((o, was, now) -> body.show(now));
        this.content.set(content);
    }

    @Override public boolean web_fillsWidth() { return true; }
    @Override protected String web_naturalDisplay() { return "flex"; }

    @Override
    protected MutableElement_I<?> web_render() {
        return div(styleAttr("flex-direction:column"), Bind.pseudoClass("expanded", expanded), Bind.pseudoClass("collapsed", expanded.map(e -> !e)),
            button(typeButton(), class_("title"), styleAttr("display:flex;align-items:center"), Bind.disabled(disableProperty()),
                Bind.attr("aria-expanded", expanded), onclick(() -> { if (isCollapsible()) setExpanded(!isExpanded()); }),
                div(class_("arrow-button"), Bind.style("display", collapsible.map(c -> c ? null : "none")), div(class_("arrow"))),
                web_content()),
            body.web_fragment());
    }

    public final BooleanProperty expandedProperty() { return expanded; }
    public final boolean isExpanded() { return expanded.get(); }
    public final void setExpanded(boolean value) { expanded.set(value); }
    public final BooleanProperty collapsibleProperty() { return collapsible; }
    public final boolean isCollapsible() { return collapsible.get(); }
    public final void setCollapsible(boolean value) { collapsible.set(value); }
    public final ObjectProperty<Node> contentProperty() { return content; }
    public final Node getContent() { return content.get(); }
    public final void setContent(Node value) { content.set(value); }
}
