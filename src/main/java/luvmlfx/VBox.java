package luvmlfx;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import luvx.mutable.MutableElement_I;

/** Children in a column, {@code spacing} pixels apart: a CSS flex column. */
public class VBox extends Pane {
    final DoubleProperty spacing = new SimpleDoubleProperty(this, "spacing", 0);

    public VBox(Node... children) { this(0, children); }

    public VBox(double spacing, Node... children) {
        this.spacing.set(spacing);
        getStyleClass().add("vbox");
        getChildren().addAll(children);
    }

    @Override
    protected MutableElement_I<?> render() {
        return div(styleAttr("display:flex;flex-direction:column;align-items:flex-start"), Bind.style("gap", Bind.px(spacing)), childrenFragment());
    }

    public final DoubleProperty spacingProperty() { return spacing; }
    public final double getSpacing() { return spacing.get(); }
    public final void setSpacing(double value) { spacing.set(value); }
}
