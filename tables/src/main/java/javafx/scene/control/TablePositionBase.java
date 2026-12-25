package javafx.scene.control;

/** A cell of a table by its row and column. */
public abstract class TablePositionBase<TC extends TableColumnBase> {
    private final int row;
    private final TC column;

    protected TablePositionBase(int row, TC column) {
        this.row = row;
        this.column = column;
    }

    public int getRow() { return row; }
    /** The column's place among the visible ones, -1 without a column. */
    public abstract int getColumn();
    public TC getTableColumn() { return column; }

    @Override public boolean equals(Object other) { return other instanceof TablePositionBase<?> p && p.row == row && p.column == column; }
    @Override public int hashCode() { return 79 * row + (column == null ? 0 : column.hashCode()); }
}
