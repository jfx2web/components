package javafx.scene.control;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.event.EventHandler;
import javafx.util.Callback;
import jfx2web.CellEdit;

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

    /** The direction a click on the header sorts in. */
    public enum SortType { ASCENDING, DESCENDING }

    /** What the handlers of an edit are given. */
    public static class CellEditEvent<S, T> extends CellEdit<S, T> {
        CellEditEvent(TableColumn<S, T> column, S rowValue, int row, T oldValue, T newValue) { super(column, rowValue, row, oldValue, newValue); }

        public TableColumn<S, T> getTableColumn() { return (TableColumn<S, T>) web_column; }
        public TableView<S> getTableView() { return getTableColumn().getTableView(); }
        public TablePosition<S, T> getTablePosition() { return new TablePosition<>(getTableView(), web_row, getTableColumn()); }
    }

    final ObjectProperty<SortType> sortType = new SimpleObjectProperty<>(this, "sortType", SortType.ASCENDING);
    final ObjectProperty<Callback<CellDataFeatures<S, T>, ObservableValue<T>>> cellValueFactory = new SimpleObjectProperty<>(this, "cellValueFactory");
    final ObjectProperty<Callback<TableColumn<S, T>, TableCell<S, T>>> cellFactory = new SimpleObjectProperty<>(this, "cellFactory");

    public TableColumn() { this(""); }

    public TableColumn(String text) {
        super(text);
        sortType.addListener(o -> web_sort());
    }

    @Override public boolean web_descending() { return sortType.get() == SortType.DESCENDING; }
    @Override public void web_descending(boolean value) { sortType.set(value ? SortType.DESCENDING : SortType.ASCENDING); }
    @Override public CellEdit<S, T> web_edit(S rowValue, int row, T oldValue, T newValue) { return new CellEditEvent<>(this, rowValue, row, oldValue, newValue); }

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
    public final ObjectProperty<SortType> sortTypeProperty() { return sortType; }
    public final SortType getSortType() { return sortType.get(); }
    public final void setSortType(SortType value) { sortType.set(value); }
    public final ObjectProperty<EventHandler<CellEditEvent<S, T>>> onEditStartProperty() { return web_as(web_onEditStart); }
    public final EventHandler<CellEditEvent<S, T>> getOnEditStart() { return onEditStartProperty().get(); }
    public final void setOnEditStart(EventHandler<CellEditEvent<S, T>> value) { onEditStartProperty().set(value); }
    public final ObjectProperty<EventHandler<CellEditEvent<S, T>>> onEditCommitProperty() { return web_as(web_onEditCommit); }
    public final EventHandler<CellEditEvent<S, T>> getOnEditCommit() { return onEditCommitProperty().get(); }
    public final void setOnEditCommit(EventHandler<CellEditEvent<S, T>> value) { onEditCommitProperty().set(value); }
    public final ObjectProperty<EventHandler<CellEditEvent<S, T>>> onEditCancelProperty() { return web_as(web_onEditCancel); }
    public final EventHandler<CellEditEvent<S, T>> getOnEditCancel() { return onEditCancelProperty().get(); }
    public final void setOnEditCancel(EventHandler<CellEditEvent<S, T>> value) { onEditCancelProperty().set(value); }
}
