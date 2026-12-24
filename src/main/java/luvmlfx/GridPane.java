package luvmlfx;

import static luvml.E.*;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/** Children in cells, by column and row: a CSS grid. A column or row with an ALWAYS or SOMETIMES grow child takes the spare room. */
public class GridPane extends Pane {
    final DoubleProperty hgap = new SimpleDoubleProperty(this, "hgap", 0);
    final DoubleProperty vgap = new SimpleDoubleProperty(this, "vgap", 0);
    final ObjectProperty<Pos> alignment = new SimpleObjectProperty<>(this, "alignment", Pos.TOP_LEFT);

    public GridPane() { getStyleClass().add("grid-pane"); }

    public void add(Node child, int column, int row) { add(child, column, row, 1, 1); }

    public void add(Node child, int column, int row, int columnSpan, int rowSpan) {
        setConstraints(child, column, row, columnSpan, rowSpan);
        getChildren().add(child);
    }

    public static void setConstraints(Node child, int column, int row) { setConstraints(child, column, row, 1, 1); }

    public static void setConstraints(Node child, int column, int row, int columnSpan, int rowSpan) {
        child.at.column = column;
        child.at.row = row;
        child.at.columnSpan = columnSpan;
        child.at.rowSpan = rowSpan;
        child.constrained();
    }

    public static void setColumnIndex(Node child, int value) { child.at.column = value; child.constrained(); }
    public static void setRowIndex(Node child, int value) { child.at.row = value; child.constrained(); }
    public static void setColumnSpan(Node child, int value) { child.at.columnSpan = value; child.constrained(); }
    public static void setRowSpan(Node child, int value) { child.at.rowSpan = value; child.constrained(); }
    public static void setHgrow(Node child, Priority value) { child.at.hgrow = value; child.constrained(); }
    public static void setVgrow(Node child, Priority value) { child.at.vgrow = value; child.constrained(); }
    public static void setHalignment(Node child, HPos value) { child.at.halignment = value; child.constrained(); }
    public static void setValignment(Node child, VPos value) { child.at.valignment = value; child.constrained(); }
    public static void setMargin(Node child, Insets value) { child.at.margin = value; child.constrained(); }

    @Override protected String naturalDisplay() { return "grid"; }

    @Override
    protected void place(Node child) {
        var at = child.at;
        set(child, "grid-column", (at.column + 1) + " / span " + at.columnSpan);
        set(child, "grid-row", (at.row + 1) + " / span " + at.rowSpan);
        Cells.align(this, child, at.halignment == null ? "flex-start" : at.halignment.css, at.valignment == null ? "center" : at.valignment.css);
    }

    @Override
    void arranged(JSObject box) {
        Dom.style(box, "grid-template-columns", tracks(true));
        Dom.style(box, "grid-template-rows", tracks(false));
    }

    private String tracks(boolean columns) {
        var count = 0;
        for (var c : children) count = Math.max(count, columns ? c.at.column + c.at.columnSpan : c.at.row + c.at.rowSpan);
        var tracks = new StringBuilder();
        for (var i = 0; i < count; i++) {
            var grows = false;
            for (var c : children) {
                var priority = columns ? c.at.hgrow : c.at.vgrow;
                if ((columns ? c.at.column : c.at.row) == i && priority != null && priority != Priority.NEVER) grows = true;
            }
            tracks.append(grows ? "minmax(auto,1fr) " : "auto ");
        }
        return count == 0 ? null : tracks.toString().trim();
    }

    @Override
    protected MutableElement_I<?> render() {
        return div(Bind.style("column-gap", Bind.px(hgap)), Bind.style("row-gap", Bind.px(vgap)),
            Bind.style("justify-content", alignment.map(p -> p.horizontal)), Bind.style("align-content", alignment.map(p -> p.vertical)),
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
}
