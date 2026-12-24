package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import luvx.mutable.MutableElement_I;

/** Children in a column, {@code spacing} pixels apart: a CSS flex column. */
public class VBox extends Pane {
    final DoubleProperty spacing = new SimpleDoubleProperty(this, "spacing", 0);
    final ObjectProperty<Pos> alignment = new SimpleObjectProperty<>(this, "alignment", Pos.TOP_LEFT);
    final BooleanProperty fillWidth = new SimpleBooleanProperty(this, "fillWidth", true);

    public VBox(Node... children) { this(0, children); }

    public VBox(double spacing, Node... children) {
        this.spacing.set(spacing);
        getStyleClass().add("vbox");
        fillWidth.addListener((o, was, now) -> relayoutAll());
        getChildren().addAll(children);
    }

    public static void setVgrow(Node child, Priority value) { child.grow.set(value); }

    public static void setMargin(Node child, Insets value) {
        child.at.margin = value;
        child.constrained();
    }

    @Override protected String naturalDisplay() { return "flex"; }

    @Override
    protected void place(Node child) {
        var wide = fillWidth.get() && Cells.wide(child);
        set(child, "align-self", wide ? "stretch" : null);
        Cells.grow(this, child, wide, false);
        set(child, "flex-basis", child.usualHeight() < 0 ? null : Dom.px(child.usualHeight()));
        if (child instanceof Parent group && group.grouped) set(child, "margin-bottom", group.beyond() == 0 ? null : Dom.px(group.beyond() + (child.at.margin == null ? 0 : child.at.margin.getBottom())));
    }

    @Override
    protected MutableElement_I<?> render() {
        return div(styleAttr("flex-direction:column"), Bind.style("gap", Bind.px(spacing)),
            Bind.style("justify-content", alignment.map(p -> p.vertical.equals("baseline") ? "flex-start" : p.vertical)),
            Bind.style("align-items", alignment.map(p -> p.horizontal)), childrenFragment());
    }

    public final BooleanProperty fillWidthProperty() { return fillWidth; }
    public final boolean isFillWidth() { return fillWidth.get(); }
    public final void setFillWidth(boolean value) { fillWidth.set(value); }
    public final DoubleProperty spacingProperty() { return spacing; }
    public final double getSpacing() { return spacing.get(); }
    public final void setSpacing(double value) { spacing.set(value); }
    public final ObjectProperty<Pos> alignmentProperty() { return alignment; }
    public final Pos getAlignment() { return alignment.get(); }
    public final void setAlignment(Pos value) { alignment.set(value); }
}
