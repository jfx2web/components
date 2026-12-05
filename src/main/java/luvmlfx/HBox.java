package luvmlfx;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import luvx.mutable.MutableElement_I;

/** Children in a row, {@code spacing} pixels apart: a CSS flex row. */
public class HBox extends Pane {
    final DoubleProperty spacing = new SimpleDoubleProperty(this, "spacing", 0);

    public HBox(Node... children) { this(0, children); }

    public HBox(double spacing, Node... children) {
        this.spacing.set(spacing);
        getStyleClass().add("hbox");
        getChildren().addAll(children);
    }

    @Override
    protected MutableElement_I<?> render() {
        return div(styleAttr("display:flex;flex-direction:row;align-items:center"), Bind.style("gap", Bind.px(spacing)), childrenFragment());
    }

    public final DoubleProperty spacingProperty() { return spacing; }
    public final double getSpacing() { return spacing.get(); }
    public final void setSpacing(double value) { spacing.set(value); }
}
