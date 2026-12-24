package jfx2web;

/** JavaFX's first showing of a table: a column left at the default width takes that of its header and its first rows. */
final class ColumnFit {
    static final int ROWS = 30, PADDING = 10;

    private ColumnFit() {}

    static void fit(ColumnView<?, ?> view) {
        for (var i = 0; i < view.leaves.size() && i < view.headers.size(); i++) {
            var column = view.leaves.get(i);
            if (column.getPrefWidth() != TableColumnBase.DEFAULT_WIDTH || !column.isResizable()) continue;
            var widest = ColumnDom.natural(view.headers.get(i).element());
            for (var row = 0; row < Math.min(ROWS, view.flow.cells.size()); row++)
                widest = Math.max(widest, ColumnDom.natural(view.flow.cells.get(row).getChildrenUnmodifiable().get(i).element()));
            column.resize(Math.ceil(widest) + PADDING);
        }
    }
}
