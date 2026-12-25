package javafx.scene.control;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.util.Callback;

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

    final ObjectProperty<Callback<CellDataFeatures<S, T>, ObservableValue<T>>> cellValueFactory = new SimpleObjectProperty<>(this, "cellValueFactory");
    final ObjectProperty<Callback<TreeTableColumn<S, T>, TreeTableCell<S, T>>> cellFactory = new SimpleObjectProperty<>(this, "cellFactory");

    public TreeTableColumn() { this(""); }

    public TreeTableColumn(String text) { super(text); }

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
}
