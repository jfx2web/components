package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import java.util.ArrayList;
import java.util.List;
import luvx.mutable.MutableElement_I;

/** A row of a {@link TableView}, one {@link TableCell} per column. A rowFactory may override {@link #updateItem}, calling super. */
public class TableRow<S> extends IndexedCell<S> {
    TableView<S> tableView;
    private final List<TableCell<S, ?>> cells = new ArrayList<>();

    public TableRow() { getStyleClass().add("table-row-cell"); }

    @Override protected String naturalDisplay() { return "flex"; }

    void columns(TableView<S> table) {
        tableView = table;
        for (var column : table.getVisibleLeafColumns()) add(column);
    }

    private <T> void add(TableColumn<S, T> column) {
        var factory = column.getCellFactory();
        var cell = factory == null ? new TableCell<S, T>() : factory.call(column);
        cell.column = column;
        cell.view = tableView;
        cell.tableRow = this;
        cell.index.bind(index);
        cell.getStyleClass().addAll(column.getStyleClass());
        cells.add(cell);
        getChildren().add(cell);
    }

    @Override
    protected void updateItem(S item, boolean empty) {
        super.updateItem(item, empty);
        for (var cell : cells) cell.show(item, empty);
    }

    @Override
    protected MutableElement_I<?> render() {
        return states(div(attr("role", "row"), styleAttr("display:flex;width:max-content;min-width:100%"), childrenFragment(), onclick(e -> {
            if (tableView != null) RowInput.click(tableView, tableView.getSelectionModel(), getIndex(), e);
        })));
    }

    public final TableView<S> getTableView() { return tableView; }
}
