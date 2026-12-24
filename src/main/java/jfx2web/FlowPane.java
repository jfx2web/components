package jfx2web;

import static luvml.E.*;

import javafx.beans.binding.Bindings;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import luvx.mutable.MutableElement_I;

/** Children one after another, wrapping at the edge: a wrapping CSS flex box. */
public class FlowPane extends Pane {
    final DoubleProperty hgap = new SimpleDoubleProperty(this, "hgap", 0);
    final DoubleProperty vgap = new SimpleDoubleProperty(this, "vgap", 0);
    final ObjectProperty<Pos> alignment = new SimpleObjectProperty<>(this, "alignment", Pos.TOP_LEFT);
    final ObjectProperty<Orientation> orientation = new SimpleObjectProperty<>(this, "orientation", Orientation.HORIZONTAL);

    public FlowPane(Node... children) { this(0, 0, children); }

    public FlowPane(double hgap, double vgap, Node... children) { this(Orientation.HORIZONTAL, hgap, vgap, children); }

    public FlowPane(Orientation orientation, double hgap, double vgap, Node... children) {
        this.orientation.set(orientation);
        this.hgap.set(hgap);
        this.vgap.set(vgap);
        getStyleClass().add("flow-pane");
        getChildren().addAll(children);
    }

    public static void setMargin(Node child, Insets value) {
        child.at.margin = value;
        child.constrained();
    }

    @Override protected String naturalDisplay() { return "flex"; }

    /** The flex box places them. */
    @Override protected void place(Node child) {}

    @Override
    protected MutableElement_I<?> render() {
        var across = orientation.map(o -> o == Orientation.HORIZONTAL);
        return div(Pseudo.of("horizontal", across), Pseudo.of("vertical", across.map(a -> !a)),
            Bind.style("flex-flow", across.map(a -> a ? "row wrap" : "column wrap")),
            Bind.style("column-gap", Bind.px(hgap)), Bind.style("row-gap", Bind.px(vgap)),
            Bind.style("justify-content", Bindings.createStringBinding(() -> across.getValue() ? getAlignment().horizontal : getAlignment().vertical, alignment, orientation)),
            Bind.style("align-content", Bindings.createStringBinding(() -> across.getValue() ? getAlignment().vertical : getAlignment().horizontal, alignment, orientation)),
            Bind.style("align-items", across.map(a -> a ? "center" : "flex-start")),
            childrenFragment());
    }

    public final DoubleProperty hgapProperty() { return hgap; }
    public final double getHgap() { return hgap.get(); }
    public final void setHgap(double value) { hgap.set(value); }
    public final DoubleProperty vgapProperty() { return vgap; }
    public final double getVgap() { return vgap.get(); }
    public final void setVgap(double value) { vgap.set(value); }
    public final ObjectProperty<Pos> alignmentProperty() { return alignment; }
    public final Pos getAlignment() { return alignment.get(); }
    public final void setAlignment(Pos value) { alignment.set(value); }
    public final ObjectProperty<Orientation> orientationProperty() { return orientation; }
    public final Orientation getOrientation() { return orientation.get(); }
    public final void setOrientation(Orientation value) { orientation.set(value); }
}
