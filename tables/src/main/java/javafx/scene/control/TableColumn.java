package javafx.scene.control;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.util.Callback;

/**
 * A column of a {@link TableView}: its header text, the value it shows of a row's item, how it shows it, its width
 * (dragged by the header's edge; a column left at the default 80 is fitted to its content when first shown), how it sorts
 * (a click on the header) and how it is edited.
 */
public class TableColumn<S, T> extends TableColumnBase<S, T> {
    /** What a column's cellValueFactory is given; JavaFX's TableColumn.CellDataFeatures. */
    public static final class CellDataFeatures<S, T> {
        final TableView<S> tableView;
        final TableColumn<S, T> tableColumn;
        final S value;

        CellDataFeatures(TableView<S> tableView, TableColumn<S, T> tableColumn, S value) {
            this.tableView = tableView;
            this.tableColumn = tableColumn;
            this.value = value;
        }

        public S getValue() { return value; }
        public TableColumn<S, T> getTableColumn() { return tableColumn; }
        public TableView<S> getTableView() { return tableView; }
    }

    final ObjectProperty<Callback<CellDataFeatures<S, T>, ObservableValue<T>>> cellValueFactory = new SimpleObjectProperty<>(this, "cellValueFactory");
    final ObjectProperty<Callback<TableColumn<S, T>, TableCell<S, T>>> cellFactory = new SimpleObjectProperty<>(this, "cellFactory");

    public TableColumn() { this(""); }

    public TableColumn(String text) { super(text); }

    @Override
    public ObservableValue<T> getCellObservableValue(S item) {
        var factory = cellValueFactory.get();
        return factory == null ? null : factory.call(new CellDataFeatures<>(getTableView(), this, item));
    }

    public final TableView<S> getTableView() { return (TableView<S>) web_view; }
    public final ObjectProperty<Callback<CellDataFeatures<S, T>, ObservableValue<T>>> cellValueFactoryProperty() { return cellValueFactory; }
    public final Callback<CellDataFeatures<S, T>, ObservableValue<T>> getCellValueFactory() { return cellValueFactory.get(); }
    public final void setCellValueFactory(Callback<CellDataFeatures<S, T>, ObservableValue<T>> value) { cellValueFactory.set(value); }
    public final ObjectProperty<Callback<TableColumn<S, T>, TableCell<S, T>>> cellFactoryProperty() { return cellFactory; }
    public final Callback<TableColumn<S, T>, TableCell<S, T>> getCellFactory() { return cellFactory.get(); }
    public final void setCellFactory(Callback<TableColumn<S, T>, TableCell<S, T>> value) { cellFactory.set(value); }
}
