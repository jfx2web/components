package javafx.scene.control;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.event.EventHandler;
import javafx.util.Callback;
import jfx2web.CellEdit;

/** A column of a {@link TreeTableView}: as {@link TableColumn}, its rows' items being TreeItems. */
public class TreeTableColumn<S, T> extends TableColumnBase<TreeItem<S>, T> {
    /** What a tree table column's cellValueFactory is given; JavaFX's TreeTableColumn.CellDataFeatures. */
    public static final class CellDataFeatures<S, T> {
        final TreeTableView<S> treeTableView;
        final TreeTableColumn<S, T> treeTableColumn;
        final TreeItem<S> value;

        CellDataFeatures(TreeTableView<S> treeTableView, TreeTableColumn<S, T> treeTableColumn, TreeItem<S> value) {
            this.treeTableView = treeTableView;
            this.treeTableColumn = treeTableColumn;
            this.value = value;
        }

        public TreeItem<S> getValue() { return value; }
        public TreeTableColumn<S, T> getTreeTableColumn() { return treeTableColumn; }
        public TreeTableView<S> getTreeTableView() { return treeTableView; }
    }

    /** The direction a click on the header sorts in. */
    public enum SortType { ASCENDING, DESCENDING }

    /** What the handlers of an edit are given. */
    public static class CellEditEvent<S, T> extends CellEdit<TreeItem<S>, T> {
        CellEditEvent(TreeTableColumn<S, T> column, TreeItem<S> rowValue, int row, T oldValue, T newValue) { super(column, rowValue, row, oldValue, newValue); }

        public TreeTableColumn<S, T> getTableColumn() { return (TreeTableColumn<S, T>) web_column; }
        public TreeTableView<S> getTreeTableView() { return getTableColumn().getTreeTableView(); }
        public TreeTablePosition<S, T> getTreeTablePosition() { return new TreeTablePosition<>(getTreeTableView(), web_row, getTableColumn()); }
    }

    final ObjectProperty<SortType> sortType = new SimpleObjectProperty<>(this, "sortType", SortType.ASCENDING);
    final ObjectProperty<Callback<CellDataFeatures<S, T>, ObservableValue<T>>> cellValueFactory = new SimpleObjectProperty<>(this, "cellValueFactory");
    final ObjectProperty<Callback<TreeTableColumn<S, T>, TreeTableCell<S, T>>> cellFactory = new SimpleObjectProperty<>(this, "cellFactory");

    public TreeTableColumn() { this(""); }

    public TreeTableColumn(String text) {
        super(text);
        sortType.addListener(o -> web_sort());
    }

    @Override public boolean web_descending() { return sortType.get() == SortType.DESCENDING; }
    @Override public void web_descending(boolean value) { sortType.set(value ? SortType.DESCENDING : SortType.ASCENDING); }
    @Override public CellEdit<TreeItem<S>, T> web_edit(TreeItem<S> rowValue, int row, T oldValue, T newValue) { return new CellEditEvent<>(this, rowValue, row, oldValue, newValue); }

    @Override
    public ObservableValue<T> getCellObservableValue(TreeItem<S> item) {
        var factory = cellValueFactory.get();
        return factory == null ? null : factory.call(new CellDataFeatures<>(getTreeTableView(), this, item));
    }

    public final TreeTableView<S> getTreeTableView() { return (TreeTableView<S>) web_view; }
    public final ObjectProperty<Callback<CellDataFeatures<S, T>, ObservableValue<T>>> cellValueFactoryProperty() { return cellValueFactory; }
    public final Callback<CellDataFeatures<S, T>, ObservableValue<T>> getCellValueFactory() { return cellValueFactory.get(); }
    public final void setCellValueFactory(Callback<CellDataFeatures<S, T>, ObservableValue<T>> value) { cellValueFactory.set(value); }
    public final ObjectProperty<Callback<TreeTableColumn<S, T>, TreeTableCell<S, T>>> cellFactoryProperty() { return cellFactory; }
    public final Callback<TreeTableColumn<S, T>, TreeTableCell<S, T>> getCellFactory() { return cellFactory.get(); }
    public final void setCellFactory(Callback<TreeTableColumn<S, T>, TreeTableCell<S, T>> value) { cellFactory.set(value); }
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
