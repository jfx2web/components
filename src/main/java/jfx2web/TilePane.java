package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.binding.Bindings;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import luvx.mutable.MutableElement_I;

/**
 * Children in tiles of one size: a CSS grid. With a prefTileWidth it fits as many columns as there is room for; without,
 * there are prefColumns columns as wide as the widest child (CSS cannot wrap by a width it would have to measure).
 */
public class TilePane extends Pane {
    final DoubleProperty hgap = new SimpleDoubleProperty(this, "hgap", 0);
    final DoubleProperty vgap = new SimpleDoubleProperty(this, "vgap", 0);
    final IntegerProperty prefColumns = new SimpleIntegerProperty(this, "prefColumns", 5);
    final DoubleProperty prefTileWidth = new SimpleDoubleProperty(this, "prefTileWidth", Region.USE_COMPUTED_SIZE);
    final DoubleProperty prefTileHeight = new SimpleDoubleProperty(this, "prefTileHeight", Region.USE_COMPUTED_SIZE);
    final ObjectProperty<Pos> alignment = new SimpleObjectProperty<>(this, "alignment", Pos.TOP_LEFT);
    final ObjectProperty<Pos> tileAlignment = new SimpleObjectProperty<>(this, "tileAlignment", Pos.CENTER);

    public TilePane(Node... children) { this(0, 0, children); }

    public TilePane(double hgap, double vgap, Node... children) {
        this.hgap.set(hgap);
        this.vgap.set(vgap);
        getStyleClass().add("tile-pane");
        tileAlignment.addListener((o, was, now) -> relayoutAll());
        getChildren().addAll(children);
    }

    private IntegerProperty prefRows;
    private ObjectProperty<Orientation> orientation;

    /** VERTICAL fills column by column, prefRows tiles each. */
    public final ObjectProperty<Orientation> orientationProperty() {
        if (orientation == null) {
            orientation = new SimpleObjectProperty<>(this, "orientation", Orientation.HORIZONTAL);
            orientation.addListener((o, was, now) -> turn());
            whenShown(el -> turn());
        }
        return orientation;
    }
    public final Orientation getOrientation() { return orientation == null ? Orientation.HORIZONTAL : orientation.get(); }
    public final void setOrientation(Orientation value) { orientationProperty().set(value); }
    public final IntegerProperty prefRowsProperty() {
        if (prefRows == null) {
            prefRows = new SimpleIntegerProperty(this, "prefRows", 5);
            prefRows.addListener((o, was, now) -> turn());
        }
        return prefRows;
    }
    public final int getPrefRows() { return prefRows == null ? 5 : prefRows.get(); }
    public final void setPrefRows(int value) { prefRowsProperty().set(value); }

    private void turn() {
        if (element == null) return;
        var down = getOrientation() == Orientation.VERTICAL;
        Dom.style(element, "grid-auto-flow", down ? "column" : null);
        Dom.style(element, "grid-template-rows", down ? "repeat(" + getPrefRows() + ",auto)" : null);
        if (down) Dom.style(element, "grid-template-columns", "none");
    }

    public static void setAlignment(Node child, Pos value) {
        child.at.alignment = value;
        child.constrained();
    }

    public static void setMargin(Node child, Insets value) {
        child.at.margin = value;
        child.constrained();
    }

    @Override protected String naturalDisplay() { return "grid"; }

    @Override
    protected void place(Node child) {
        var pos = child.at.alignment != null ? child.at.alignment : tileAlignment.get();
        Cells.align(this, child, pos.horizontal, pos.vertical);
    }

    @Override
    protected MutableElement_I<?> render() {
        var columns = Bindings.createStringBinding(() -> getPrefTileWidth() > 0 ? "repeat(auto-fill," + getPrefTileWidth() + "px)"
            : "repeat(" + getPrefColumns() + ",1fr)", prefTileWidth, prefColumns);
        return div(styleAttr("width:fit-content;max-width:100%"), Bind.style("grid-template-columns", columns),
            Bind.style("grid-auto-rows", prefTileHeight.map(h -> h.doubleValue() > 0 ? h.doubleValue() + "px" : "1fr")),
            Bind.styleIfSet("width", prefTileWidth.map(w -> w.doubleValue() > 0 ? "auto" : null)),
            Bind.style("column-gap", Bind.px(hgap)), Bind.style("row-gap", Bind.px(vgap)),
            Bind.style("justify-content", alignment.map(p -> p.horizontal)), Bind.style("align-content", alignment.map(p -> p.vertical)),
            childrenFragment());
    }

    public final DoubleProperty hgapProperty() { return hgap; }
    public final double getHgap() { return hgap.get(); }
    public final void setHgap(double value) { hgap.set(value); }
    public final DoubleProperty vgapProperty() { return vgap; }
    public final double getVgap() { return vgap.get(); }
    public final void setVgap(double value) { vgap.set(value); }
    public final IntegerProperty prefColumnsProperty() { return prefColumns; }
    public final int getPrefColumns() { return prefColumns.get(); }
    public final void setPrefColumns(int value) { prefColumns.set(value); }
    public final DoubleProperty prefTileWidthProperty() { return prefTileWidth; }
    public final double getPrefTileWidth() { return prefTileWidth.get(); }
    public final void setPrefTileWidth(double value) { prefTileWidth.set(value); }
    public final DoubleProperty prefTileHeightProperty() { return prefTileHeight; }
    public final double getPrefTileHeight() { return prefTileHeight.get(); }
    public final void setPrefTileHeight(double value) { prefTileHeight.set(value); }
    public final ObjectProperty<Pos> alignmentProperty() { return alignment; }
    public final Pos getAlignment() { return alignment.get(); }
    public final void setAlignment(Pos value) { alignment.set(value); }
    public final ObjectProperty<Pos> tileAlignmentProperty() { return tileAlignment; }
    public final Pos getTileAlignment() { return tileAlignment.get(); }
    public final void setTileAlignment(Pos value) { tileAlignment.set(value); }
}
