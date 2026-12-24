package jfx2web;

import java.util.List;
import org.teavm.jso.JSObject;

/** What a list or table shows below its last row, as JavaFX does with empty cells: the rows' two colours, and the columns' edges. */
final class EmptyRows {
    private final boolean striped, ruled;
    private JSObject room;
    private List<? extends TableColumnBase<?, ?>> columns = List.of();
    private boolean open;

    EmptyRows(boolean striped, boolean ruled) {
        this.striped = striped;
        this.ruled = ruled;
    }

    void show(JSObject box, double height, int rows, int place) {
        if (height <= 0) return;
        if (room == null) {
            room = RowDom.emptyRows(box);
            draw();
        }
        RowDom.emptyFrom(box, room, rows * height);
        if (striped) Dom.style(room, "background", "repeating-linear-gradient(to bottom," + stripe(rows, 0, height) + "," + stripe(rows + 1, height, height) + ")");
        RowDom.place(box, room, place);
    }

    private String stripe(int row, double at, double height) {
        var colour = row % 2 == 0 ? "var(--fx-control-inner-background) " : "var(--fx-control-inner-background-alt) ";
        var line = "var(--fx-table-cell-border-color) ";
        double end = at + height, inner = ruled ? end - 1 : end;
        return colour + at + "px " + inner + "px" + (ruled ? "," + line + inner + "px " + end + "px" : "");
    }

    /** The last column has no edge where the columns fill the view. */
    void columns(List<? extends TableColumnBase<?, ?>> shown, boolean filled) {
        columns = shown;
        open = !filled;
        if (room != null) draw();
    }

    private void draw() {
        Dom.clear(room);
        for (var i = 0; i < columns.size(); i++) RowDom.columnLine(room, columns.get(i).number, open || i < columns.size() - 1);
    }
}
