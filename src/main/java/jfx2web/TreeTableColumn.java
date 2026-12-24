package jfx2web;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.util.Callback;

/** A column of a {@link TreeTableView}: as {@link TableColumn}, its rows' items being TreeItems. */
public class TreeTableColumn<S, T> extends TableColumnBase<TreeItem<S>, T> {
    final ObjectProperty<Callback<TreeTableCellDataFeatures<S, T>, ObservableValue<T>>> cellValueFactory = new SimpleObjectProperty<>(this, "cellValueFactory");
    final ObjectProperty<Callback<TreeTableColumn<S, T>, TreeTableCell<S, T>>> cellFactory = new SimpleObjectProperty<>(this, "cellFactory");

    public TreeTableColumn() { this(""); }

    public TreeTableColumn(String text) { super(text); }

    @Override
    public ObservableValue<T> getCellObservableValue(TreeItem<S> item) {
        var factory = cellValueFactory.get();
        return factory == null ? null : factory.call(new TreeTableCellDataFeatures<>(getTreeTableView(), this, item));
    }

    public final TreeTableView<S> getTreeTableView() { return (TreeTableView<S>) view; }
    public final ObjectProperty<Callback<TreeTableCellDataFeatures<S, T>, ObservableValue<T>>> cellValueFactoryProperty() { return cellValueFactory; }
    public final Callback<TreeTableCellDataFeatures<S, T>, ObservableValue<T>> getCellValueFactory() { return cellValueFactory.get(); }
    public final void setCellValueFactory(Callback<TreeTableCellDataFeatures<S, T>, ObservableValue<T>> value) { cellValueFactory.set(value); }
    public final ObjectProperty<Callback<TreeTableColumn<S, T>, TreeTableCell<S, T>>> cellFactoryProperty() { return cellFactory; }
    public final Callback<TreeTableColumn<S, T>, TreeTableCell<S, T>> getCellFactory() { return cellFactory.get(); }
    public final void setCellFactory(Callback<TreeTableColumn<S, T>, TreeTableCell<S, T>> value) { cellFactory.set(value); }
}
