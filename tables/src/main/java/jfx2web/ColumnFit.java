package jfx2web;

import javafx.scene.control.TableColumnBase;

/** JavaFX's first showing of a table: a column left at the default width takes that of its header and its first rows. */
final class ColumnFit {
    static final int ROWS = 30, PADDING = 10;

    private ColumnFit() {}

    static void fit(ColumnView<?, ?> view) {
        for (var i = 0; i < view.leaves.size() && i < view.headers.size(); i++) {
            var column = view.leaves.get(i);
            if (column.getPrefWidth() != TableColumnBase.web_DEFAULT_WIDTH || !column.isResizable()) continue;
            var widest = ColumnDom.natural(view.headers.get(i).web_element());
            for (var row = 0; row < Math.min(ROWS, view.web_flow.cells.size()); row++)
                widest = Math.max(widest, ColumnDom.natural(view.web_flow.cells.get(row).getChildrenUnmodifiable().get(i).web_element()));
            column.web_resize(Math.ceil(widest) + PADDING);
        }
    }
}
