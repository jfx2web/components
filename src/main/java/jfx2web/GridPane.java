package jfx2web;

import static luvml.E.*;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/**
 * Children in cells, by column and row: a CSS grid. A column or row with an ALWAYS or SOMETIMES grow child takes the
 * spare room; column and row constraints size their track.
 */
public class GridPane extends Pane {
    final DoubleProperty hgap = new SimpleDoubleProperty(this, "hgap", 0);
    final DoubleProperty vgap = new SimpleDoubleProperty(this, "vgap", 0);
    final ObjectProperty<Pos> alignment = new SimpleObjectProperty<>(this, "alignment", Pos.TOP_LEFT);

    private ObservableList<ColumnConstraints> columns;
    private ObservableList<RowConstraints> rows;
    private BooleanProperty gridLinesVisible;

    public GridPane() { getStyleClass().add("grid-pane"); }

    public final ObservableList<ColumnConstraints> getColumnConstraints() {
        if (columns == null) {
            columns = FXCollections.observableArrayList();
            columns.addListener((ListChangeListener<ColumnConstraints>) c -> {
                for (var each : columns) each.changed = this::relayoutAll;
                relayoutAll();
            });
        }
        return columns;
    }

    public final ObservableList<RowConstraints> getRowConstraints() {
        if (rows == null) {
            rows = FXCollections.observableArrayList();
            rows.addListener((ListChangeListener<RowConstraints>) c -> {
                for (var each : rows) each.changed = this::relayoutAll;
                relayoutAll();
            });
        }
        return rows;
    }

    /** Lines between the cells, to see the grid while building it. */
    public final BooleanProperty gridLinesVisibleProperty() {
        if (gridLinesVisible == null) {
            gridLinesVisible = new SimpleBooleanProperty(this, "gridLinesVisible");
            gridLinesVisible.addListener((o, was, now) -> relayoutAll());
        }
        return gridLinesVisible;
    }
    public final boolean isGridLinesVisible() { return gridLinesVisible != null && gridLinesVisible.get(); }
    public final void setGridLinesVisible(boolean value) { gridLinesVisibleProperty().set(value); }

    public void addRow(int row, Node... children) {
        var at = 0;
        for (var c : getChildren()) if (c.at.row == row) at = Math.max(at, c.at.column + c.at.columnSpan);
        for (var child : children) add(child, at++, row);
    }

    public void addColumn(int column, Node... children) {
        var at = 0;
        for (var c : getChildren()) if (c.at.column == column) at = Math.max(at, c.at.row + c.at.rowSpan);
        for (var child : children) add(child, column, at++);
    }

    public static void setConstraints(Node child, int column, int row, int columnSpan, int rowSpan, HPos halignment, VPos valignment) {
        setConstraints(child, column, row, columnSpan, rowSpan, halignment, valignment, null, null, null);
    }

    public static void setConstraints(Node child, int column, int row, int columnSpan, int rowSpan, HPos halignment, VPos valignment,
        Priority hgrow, Priority vgrow) {
        setConstraints(child, column, row, columnSpan, rowSpan, halignment, valignment, hgrow, vgrow, null);
    }

    public static void setConstraints(Node child, int column, int row, int columnSpan, int rowSpan, HPos halignment, VPos valignment,
        Priority hgrow, Priority vgrow, Insets margin) {
        child.at.halignment = halignment;
        child.at.valignment = valignment;
        child.at.hgrow = hgrow;
        child.at.vgrow = vgrow;
        child.at.margin = margin;
        setConstraints(child, column, row, columnSpan, rowSpan);
    }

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
        var column = columns != null && at.column < columns.size() ? columns.get(at.column) : null;
        var row = rows != null && at.row < rows.size() ? rows.get(at.row) : null;
        var h = at.halignment != null ? at.halignment : column == null ? null : column.getHalignment();
        var v = at.valignment != null ? at.valignment : row == null ? null : row.getValignment();
        Cells.align(this, child, h == null ? "flex-start" : h.css, v == null ? "center" : v.css);
        if (column != null && !column.isFillWidth()) set(child, "justify-self", h == null ? "flex-start" : h.css);
        if (row != null && !row.isFillHeight()) set(child, "align-self", v == null ? "center" : v.css);
    }

    @Override
    protected void arranged(JSObject box) {
        Dom.style(box, "grid-template-columns", tracks(true));
        Dom.style(box, "grid-template-rows", tracks(false));
        if (gridLinesVisible != null) GridLines.draw(box, gridLinesVisible.get() ? count(true) : 0, count(false));
    }

    private int count(boolean across) {
        var count = across ? columns == null ? 0 : columns.size() : rows == null ? 0 : rows.size();
        for (var c : children) count = Math.max(count, across ? c.at.column + c.at.columnSpan : c.at.row + c.at.rowSpan);
        return count;
    }

    /** Whether a child ends in this track: JavaFX gives the room of a spanning child to the last track it spans. */
    private boolean ends(boolean across, int track) {
        for (var c : children) if (across ? c.at.column + c.at.columnSpan - 1 == track : c.at.row + c.at.rowSpan - 1 == track) return true;
        return false;
    }

    private double percents(boolean across) {
        var sum = 0.0;
        if (across && columns != null) for (var c : columns) sum += Math.max(0, c.getPercentWidth());
        if (!across && rows != null) for (var r : rows) sum += Math.max(0, r.getPercentHeight());
        return sum;
    }

    private String tracks(boolean columns) {
        var count = count(columns);
        var tracks = new StringBuilder();
        var whole = percents(columns) == 100;
        for (var i = 0; i < count; i++) {
            var grows = false;
            for (var c : children) {
                var priority = columns ? c.at.hgrow : c.at.vgrow;
                if ((columns ? c.at.column : c.at.row) == i && priority != null && priority != Priority.NEVER) grows = true;
            }
            var constrained = columns ? this.columns != null && i < this.columns.size() : rows != null && i < rows.size();
            tracks.append(constrained ? columns ? this.columns.get(i).track(whole) : rows.get(i).track(whole)
                : grows ? "minmax(auto,1fr)" : ends(columns, i) ? "auto" : "0px").append(' ');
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
