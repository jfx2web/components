package jfx2web;

import static luvml.E.*;

import javafx.beans.property.*;
import luvx.mutable.MutableElement_I;

/** Texts and other nodes one after another, wrapped as one paragraph. */
public class TextFlow extends Pane {
    final ObjectProperty<TextAlignment> textAlignment = new SimpleObjectProperty<>(this, "textAlignment", TextAlignment.LEFT);
    final DoubleProperty lineSpacing = new SimpleDoubleProperty(this, "lineSpacing");

    public TextFlow(Node... children) {
        getStyleClass().add("text-flow");
        getChildren().addAll(children);
    }

    @Override
    protected void place(Node child) {
        if (child instanceof Text text && text.element() != null) text.draw();
        set(child, "display", child instanceof Text ? "inline" : "inline-block");
        set(child, "vertical-align", "baseline");
    }

    @Override
    protected MutableElement_I<?> render() {
        return div(Bind.style("text-align", textAlignment.map(a -> a.css)),
            Bind.style("line-height", lineSpacing.map(s -> "calc(1.33em + " + s.doubleValue() + "px)")), childrenFragment());
    }

    public final ObjectProperty<TextAlignment> textAlignmentProperty() { return textAlignment; }
    public final void setTextAlignment(TextAlignment value) { textAlignment.set(value); }
    public final DoubleProperty lineSpacingProperty() { return lineSpacing; }
    public final void setLineSpacing(double value) { lineSpacing.set(value); }
}
